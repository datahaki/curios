// code by jph, gemini
package ch.alpine.curios.model.llm;

import java.awt.Container;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Path;

import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.pro.Manipulate;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.bridge.util.Text;
import ch.alpine.curios.model.MessageStack;
import ch.alpine.curios.model.OptModel;
import ch.alpine.curios.model.Role;
import ch.alpine.curios.model.pane.ChatPane;
import ch.alpine.tensor.io.Export;
import ch.alpine.tensor.io.Import;

// TODO smooth scrolling
@ReflectionMarker
class SingleChatProvider implements ManipulateProvider {
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 14);
  public Font code = new Font(Font.MONOSPACED, Font.PLAIN, 14);
  public final OptModel optModel = new OptModel();
  public transient Fuse clear = Fuse.init();
  public Text query = new Text("");
  // ---
  private final ResourceLocator resourceLocator = ResourceLocator.of(SingleChatProvider.class);
  private final Path path = resourceLocator.resolve(MessageStack.class.getName());
  private final ChatPane chatPane;

  public SingleChatProvider() {
    MessageStack messageStack = new MessageStack();
    try {
      messageStack = Import.object(path);
    } catch (Exception exception) {
      System.err.println(exception.getMessage());
    }
    chatPane = new ChatPane(messageStack);
  }

  @Override
  public Container getContainer() {
    chatPane.setFontText(font);
    chatPane.setFontCode(code);
    chatPane.setModel(optModel.name);
    if (chatPane.isBusy())
      return chatPane.jComponent();
    if (clear.getAndClear())
      chatPane.clear();
    if (!query.toString().isEmpty()) {
      chatPane.add(Role.USER, query.toString());
      chatPane.buildNext();
      query.clear();
      Manipulate.update(SingleChatProvider.this);
    }
    return chatPane.jComponent();
  }

  @Override
  public void windowClosed() {
    chatPane.cancelActiveRequest();
    try {
      Export.object(path, chatPane.messageStack());
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  static void main() {
    new SingleChatProvider().runStandalone();
  }
}
