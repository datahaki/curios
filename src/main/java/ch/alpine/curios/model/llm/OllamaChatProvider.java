// code by jph, gemini
package ch.alpine.curios.model.llm;

import java.awt.Container;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Path;

import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.pro.Manipulate;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldInitCollapsed;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.bridge.util.Text;
import ch.alpine.curios.model.MessageStack;
import ch.alpine.curios.model.OptModel;
import ch.alpine.curios.model.OptRole;
import ch.alpine.curios.model.Role;
import ch.alpine.tensor.io.Export;
import ch.alpine.tensor.io.Import;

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

  public OllamaChatProvider() {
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
    chatPane.setFont(font);
    if (chatPane.isBusy())
      return chatPane.jComponent();
    if (clear.getAndClear())
      chatPane.clear();
    chatPane.setModelAndRole(optModel.name, optRole.text.toString());
    if (!query.toString().isEmpty()) {
      chatPane.add(Role.USER, query.toString());
      query.clear();
      Manipulate.update(OllamaChatProvider.this);
      chatPane.buildNext();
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
    new OllamaChatProvider().runStandalone();
  }
}
