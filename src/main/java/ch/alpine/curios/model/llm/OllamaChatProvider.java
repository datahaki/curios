// code by jph, gemini
package ch.alpine.curios.model.llm;

import java.awt.Container;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.CancellationException;

import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingWorker;

import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.pro.Manipulate;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldInitCollapsed;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.bridge.util.Text;
import ch.alpine.curios.model.MessageStack;
import ch.alpine.curios.model.OllamaLocal;
import ch.alpine.curios.model.OptModel;
import ch.alpine.curios.model.OptRole;
import ch.alpine.curios.model.Role;
import ch.alpine.tensor.io.Export;
import ch.alpine.tensor.io.Import;
import ch.alpine.tensor.qty.Timing;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatResult;

// TODO store previous chat
// TODO smooth scrolling
@ReflectionMarker
class OllamaChatProvider implements ManipulateProvider {
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 14);
  @FieldInitCollapsed
  public final OptModel optModel = new OptModel();
  public final OptRole optRole = new OptRole();
  public transient Fuse clear = Fuse.init();
  public Text query = new Text("");
  // ---
  private final ResourceLocator resourceLocator = ResourceLocator.of(OllamaChatProvider.class);
  private final Path path = resourceLocator.resolve(MessageStack.class.getName());
  private final ChatPane chatPane;
  private final JScrollPane jScrollPane;

  public OllamaChatProvider() {
    MessageStack messageStack = new MessageStack();
    try {
      messageStack = Import.object(path);
    } catch (Exception e) {
      System.err.println(e.getMessage());
    }
    chatPane = new ChatPane(messageStack);
    jScrollPane = new JScrollPane(chatPane.jTextPane(), //
        ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, //
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
  }

  private SwingWorker<OllamaChatResult, Void> swingWorker;

  public void cancelActiveRequest() {
    if (Objects.nonNull(swingWorker))
      swingWorker.cancel(true);
  }

  public boolean isBusy() {
    return Objects.nonNull(swingWorker) //
        && !swingWorker.isDone();
  }

  @Override
  public Container getContainer() {
    chatPane.setFont(font);
    if (isBusy())
      return jScrollPane;
    final String roleText = optRole.text.toString();
    chatPane.messageStack().setModel(optModel.name);
    boolean isDirty = false;
    isDirty |= clear.getAndClear();
    isDirty |= !chatPane.messageStack().getSystemRole().orElse("").equals(roleText);
    if (isDirty) {
      chatPane.clear();
      chatPane.add(Role.SYSTEM, roleText);
    }
    if (!query.toString().isEmpty()) {
      chatPane.add(Role.USER, query.toString());
      query.clear();
      Manipulate.update(OllamaChatProvider.this);
      SwingWorker<OllamaChatResult, Void> current = new SwingWorker<>() {
        Timing timing;

        @Override
        protected OllamaChatResult doInBackground() throws Exception {
          timing = Timing.started();
          OllamaChatRequest ollamaChatRequest = chatPane.messageStack().build();
          return OllamaLocal.INSTANCE.ollama().chat(ollamaChatRequest, null);
        }

        @Override
        protected void done() {
          boolean isCurrent = swingWorker == this;
          if (isCurrent)
            swingWorker = null;
          if (isCancelled())
            return;
          try {
            OllamaChatResult ollamaChatResult = get();
            String answer = ollamaChatResult.getResponseModel().getMessage().getResponse();
            chatPane.add(Role.ASSISTANT, answer);
          } catch (CancellationException ignored) {
            // Request was cancelled before completion.
          } catch (Exception exception) {
            // append("[Error: " + exception.getMessage() + "]\n", base);
            exception.printStackTrace();
          }
          JViewport jViewport = jScrollPane.getViewport();
          jViewport.revalidate();
        }
      };
      swingWorker = current;
      current.execute();
    }
    return jScrollPane;
  }

  @Override
  public void windowClosed() {
    try {
      Export.object(path, chatPane.messageStack());
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  static void main() {
    new OllamaChatProvider().runStandalone();
  }
}
