// code by jph
package ch.alpine.curios.chat;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CancellationException;

import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingWorker;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import ch.alpine.bridge.pro.Manipulate;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Text;
import ch.alpine.curios.chat.Segment.Kind;
import io.github.ollama4j.Ollama;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatResult;
import io.github.ollama4j.models.response.Model;

@ReflectionMarker
class OllamaProvider implements ManipulateProvider {
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 14);
  @FieldSelectionCallback("models")
  public String modelName = "";
  // TODO the text pane behavior is not yet ideal!
  private String prev_modelName = null;
  public Text role = new Text("");
  private String prev_role_text = "";
  public Text query = new Text("");
  // ---
  private final Ollama ollama;
  private final JScrollPane jScrollPane;
  private final JTextPane jTextPane = new JTextPane();
  private final StyledDocument styledDocument = jTextPane.getStyledDocument();

  public List<String> models() {
    try {
      return ollama.listModels().stream() //
          .map(Model::getModelName) //
          .toList();
    } catch (OllamaException ollamaException) {
      ollamaException.printStackTrace();
    }
    return List.of();
  }

  private final Style master;
  private final Style base;
  private final Style bold;
  private final Style code;

  public OllamaProvider() {
    ollama = new Ollama(StaticHelper.HOST);
    // Configure timeout
    ollama.setRequestTimeoutSeconds(StaticHelper.TIMEOUT_SECONDS);
    try {
      if (!ollama.ping()) {
        throw new IllegalStateException("Cannot connect to Ollama at " + StaticHelper.HOST);
      }
    } catch (OllamaException ollamaException) {
      ollamaException.printStackTrace();
    }
    jTextPane.setEditable(false);
    jTextPane.setPreferredSize(new Dimension(400, 400));
    jScrollPane = new JScrollPane(jTextPane, //
        ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, //
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    master = styledDocument.addStyle("master", null);
    base = styledDocument.addStyle("base", master);
    bold = styledDocument.addStyle("bold", master);
    code = styledDocument.addStyle("code", master);
    StyleConstants.setBold(bold, true);
    StyleConstants.setForeground(bold, new Color(0, 128, 0));
    StyleConstants.setBold(code, true);
    StyleConstants.setForeground(code, new Color(32, 32, 32));
  }

  private OllamaChatResult result = null;

  private void clearTextPane() {
    try {
      styledDocument.remove(0, styledDocument.getLength());
    } catch (BadLocationException e) {
      e.printStackTrace();
    }
  }

  private SwingWorker<OllamaChatResult, Void> worker;

  public void cancelActiveRequest() {
    if (Objects.nonNull(worker))
      worker.cancel(true); //
  }

  public boolean isBusy() {
    return Objects.nonNull(worker) && !worker.isDone(); //
  }

  @Override
  public Container getContainer() {
    StyleConstants.setFontFamily(master, font.getFamily()); //
    StyleConstants.setFontSize(master, font.getSize()); //
    if (isBusy() || query.toString().isEmpty())
      return jScrollPane;
    String roleText = role.toString();
    if (!modelName.equals(prev_modelName) || !roleText.equals(prev_role_text)) {
      clearTextPane();
      prev_modelName = modelName;
      prev_role_text = roleText;
      result = null;
    }
    var reqBuilder = OllamaChatRequest.builder().withModel(modelName); //
    if (Objects.isNull(result)) {
      if (!roleText.isEmpty())
        reqBuilder.withMessage(OllamaChatMessageRole.SYSTEM, roleText); //
    } else
      reqBuilder.withMessages(result.getChatHistory()); //
    OllamaChatRequest request = reqBuilder //
        .withMessage(OllamaChatMessageRole.USER, query.toString()) //
        .build();
    try {
      styledDocument.insertString(styledDocument.getLength(), query + "\n", bold); //
    } catch (BadLocationException e) {
      e.printStackTrace();
    }
    query.clear();
    Manipulate.update(OllamaProvider.this);
    SwingWorker<OllamaChatResult, Void> current = new SwingWorker<>() {
      @Override
      protected OllamaChatResult doInBackground() throws Exception {
        return ollama.chat(request, null);
      }

      @Override
      protected void done() {
        boolean isCurrent = worker == this;
        if (isCurrent)
          worker = null; //
        if (isCancelled()) {
          return;
        }
        try {
          OllamaChatResult chatResult = get();
          if (isCurrent)
            result = chatResult; //
          String answer = chatResult.getResponseModel().getMessage().getResponse(); //
          List<Segment> list = Segment.parse(answer);
          AttributeSet attributeSet = base;
          for (Segment segment : list) {
            attributeSet = segment.kind().equals(Kind.CODE) ? code : base;
            try {
              styledDocument.insertString(styledDocument.getLength(), segment.content(), attributeSet); //
            } catch (BadLocationException badLocationException) {
              badLocationException.printStackTrace();
            }
          }
          try {
            styledDocument.insertString(styledDocument.getLength(), "\n", attributeSet); //
          } catch (BadLocationException e) {
            e.printStackTrace();
          }
        } catch (CancellationException ignored) {
          // Request was cancelled before completion.
        } catch (Exception e) {
          try {
            styledDocument.insertString(styledDocument.getLength(), "[Error: " + e.getMessage() + "]\n", base); //
          } catch (BadLocationException badLocationException) {
            badLocationException.printStackTrace();
          }
          e.printStackTrace();
        }
        jTextPane.setCaretPosition(styledDocument.getLength()); //
        JViewport jViewport = jScrollPane.getViewport();
        jViewport.revalidate();
      }
    };
    worker = current;
    current.execute();
    return jScrollPane;
  }

  static void main() {
    new OllamaProvider().runStandalone();
  }
}
