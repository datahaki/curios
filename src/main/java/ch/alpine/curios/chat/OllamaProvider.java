// code by jph
package ch.alpine.curios.chat;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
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

  private OllamaChatRequest builder;
  private OllamaChatResult result = null;

  private void clearTextPane() {
    try {
      styledDocument.remove(0, styledDocument.getLength());
    } catch (BadLocationException e) {
      e.printStackTrace();
    }
  }

  @Override
  public Container getContainer() {
    StyleConstants.setFontFamily(master, font.getFamily());
    StyleConstants.setFontSize(master, font.getSize());
    if (query.toString().isEmpty())
      return jScrollPane;
    if (!modelName.equals(prev_modelName)) {
      clearTextPane();
      builder = OllamaChatRequest.builder().withModel(prev_modelName = modelName);
      prev_role_text = null;
    }
    if (!role.toString().equals(prev_role_text)) {
      builder //
          .withMessage(OllamaChatMessageRole.SYSTEM, prev_role_text = role.toString()) //
          .build();
      IO.println("update role");
    }
    try {
      try {
        styledDocument.insertString(styledDocument.getLength(), query + "\n", bold);
      } catch (BadLocationException e) {
        e.printStackTrace();
      }
      OllamaChatRequest request;
      // Construct next request
      if (result == null) {
        request = builder //
            .withMessage(OllamaChatMessageRole.USER, query.toString()) //
            .build();
      } else {
        request = builder //
            .withMessages(result.getChatHistory()) //
            .withMessage(OllamaChatMessageRole.USER, query.toString()) //
            .build();
      }
      result = ollama.chat(request, null);
      String answer = result.getResponseModel().getMessage().getResponse();
      List<Segment> list = Segment.parse(answer);
      AttributeSet attributeSet = base;
      for (Segment segment : list)
        try {
          attributeSet = segment.kind().equals(Kind.CODE) ? code : base;
          styledDocument.insertString(styledDocument.getLength(), segment.content(), attributeSet);
        } catch (BadLocationException badLocationException) {
          badLocationException.printStackTrace();
        }
      try {
        styledDocument.insertString(styledDocument.getLength(), "\n", attributeSet);
      } catch (BadLocationException e) {
        e.printStackTrace();
      }
      query.clear();
      Manipulate.update(this);
      JViewport jViewport = jScrollPane.getViewport();
      jViewport.revalidate();
    } catch (Exception e) {
      e.printStackTrace();
    }
    return jScrollPane;
  }

  static void main() {
    new OllamaProvider().runStandalone();
  }
}
