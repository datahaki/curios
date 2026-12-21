// code by jph, gemini
package ch.alpine.curios.model.llm;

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
import ch.alpine.bridge.ref.ann.FieldInitCollapsed;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Text;
import ch.alpine.curios.model.MessageStack;
import ch.alpine.curios.model.OllamaLocal;
import ch.alpine.curios.model.OptModel;
import ch.alpine.curios.model.OptRole;
import ch.alpine.curios.model.Segment;
import ch.alpine.curios.model.Segment.Kind;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.qty.Timing;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatResult;

// TODO store previous chat
// TODO smooth scrolling
@ReflectionMarker
class OllamaChatProvider implements ManipulateProvider {
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 14);
  @FieldInitCollapsed
  public final OptModel optModel = new OptModel();
  private String prev_modelName = null;
  public final OptRole optRole = new OptRole();
  private String prev_role_text = "";
  public Text query = new Text("");
  // ---
  private final JScrollPane jScrollPane;
  private final JTextPane jTextPane = new JTextPane();
  private final StyledDocument styledDocument = jTextPane.getStyledDocument();
  private final Style master;
  private final Style base;
  private final Style bold;
  private final Style code;
  private final Style info;
  private final MessageStack messageStack = new MessageStack();

  public OllamaChatProvider() {
    jTextPane.setEditable(false);
    jTextPane.setPreferredSize(new Dimension(400, 400));
    jScrollPane = new JScrollPane(jTextPane, //
        ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, //
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    master = styledDocument.addStyle("master", null);
    base = styledDocument.addStyle("base", master);
    bold = styledDocument.addStyle("bold", master);
    code = styledDocument.addStyle("code", master);
    info = styledDocument.addStyle("info", master);
    StyleConstants.setBold(bold, true);
    StyleConstants.setForeground(bold, new Color(0, 128, 0));
    StyleConstants.setBold(code, true);
    StyleConstants.setForeground(code, new Color(32, 32, 32));
    StyleConstants.setForeground(info, new Color(128, 128, 128));
  }

  private OllamaChatResult result = null;

  private void clearTextPane() {
    try {
      styledDocument.remove(0, styledDocument.getLength());
    } catch (BadLocationException badLocationException) {
      badLocationException.printStackTrace();
    }
  }

  private SwingWorker<OllamaChatResult, Void> worker;

  public void cancelActiveRequest() {
    if (Objects.nonNull(worker))
      worker.cancel(true);
  }

  public boolean isBusy() {
    return Objects.nonNull(worker) && !worker.isDone();
  }

  @Override
  public Container getContainer() {
    StyleConstants.setFontFamily(master, font.getFamily());
    StyleConstants.setFontSize(master, font.getSize());
    if (isBusy() || query.toString().isEmpty())
      return jScrollPane;
    String roleText = optRole.text.toString();
    if (!optModel.name.equals(prev_modelName) || !roleText.equals(prev_role_text)) {
      clearTextPane();
      prev_modelName = optModel.name;
      prev_role_text = roleText;
      messageStack.clear();
      result = null;
    }
    OllamaChatRequest reqBuilder = optModel.chatRequest();
    if (Objects.isNull(result)) {
      if (!roleText.isEmpty())
        reqBuilder.withMessage(OllamaChatMessageRole.SYSTEM, roleText);
    } else
      reqBuilder.withMessages(result.getChatHistory());
    OllamaChatRequest request = reqBuilder //
        .withMessage(OllamaChatMessageRole.USER, query.toString()) //
        .build();
    append(query + "\n", bold);
    query.clear();
    Manipulate.update(OllamaChatProvider.this);
    SwingWorker<OllamaChatResult, Void> current = new SwingWorker<>() {
      Timing timing;

      @Override
      protected OllamaChatResult doInBackground() throws Exception {
        timing = Timing.started();
        return OllamaLocal.INSTANCE.ollama().chat(request, null);
      }

      @Override
      protected void done() {
        boolean isCurrent = worker == this;
        if (isCurrent)
          worker = null;
        if (isCancelled())
          return;
        try {
          OllamaChatResult ollamaChatResult = get();
          if (isCurrent)
            result = ollamaChatResult;
          String answer = ollamaChatResult.getResponseModel().getMessage().getResponse();
          List<Segment> list = Segment.parse(answer);
          append(timing.seconds().maps(DecimalForm._1) + "\n", info);
          AttributeSet attributeSet = base;
          for (Segment segment : list) {
            attributeSet = segment.kind().equals(Kind.CODE) ? code : base;
            append(segment.content(), attributeSet);
          }
          append("\n", attributeSet);
        } catch (CancellationException ignored) {
          // Request was cancelled before completion.
        } catch (Exception exception) {
          append("[Error: " + exception.getMessage() + "]\n", base);
          exception.printStackTrace();
        }
        jTextPane.setCaretPosition(styledDocument.getLength());
        JViewport jViewport = jScrollPane.getViewport();
        jViewport.revalidate();
      }
    };
    worker = current;
    current.execute();
    return jScrollPane;
  }

  private void append(String string, AttributeSet attributeSet) {
    try {
      styledDocument.insertString(styledDocument.getLength(), string, attributeSet);
    } catch (BadLocationException badLocationException) {
      badLocationException.printStackTrace();
    }
  }

  static void main() {
    new OllamaChatProvider().runStandalone();
  }
}
