// code by jph, gemini
package ch.alpine.curios.model.llm;

import java.awt.Container;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Path;

import javax.swing.JSplitPane;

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
class DualChatProvider implements ManipulateProvider {
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 14);
  @FieldInitCollapsed
  public final OptModel optModel = new OptModel();
  public final OptRole optRole = new OptRole();
  public final OptRole optHelp = new OptRole();
  public transient Fuse clear = Fuse.init();
  public Text query = new Text("");
  // ---
  private final ResourceLocator resourceLocator = ResourceLocator.of(DualChatProvider.class);
  private final Path path = resourceLocator.resolve(MessageStack.class.getName());
  private final ChatPane chatPane;
  private final ChatPane chatHelp;
  private final JSplitPane jSplitPane;

  public DualChatProvider() {
    MessageStack messageStack = new MessageStack();
    try {
      messageStack = Import.object(path);
    } catch (Exception exception) {
      System.err.println(exception.getMessage());
    }
    chatPane = new ChatPane(messageStack);
    chatHelp = new ChatPane(new MessageStack());
    jSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chatPane.jComponent(), chatHelp.jComponent());
    jSplitPane.setDividerLocation(400);
  }

  @Override
  public Container getContainer() {
    chatPane.setFont(font);
    chatHelp.setFont(font);
    if (clear.getAndClear()) {
      chatPane.clear();
      chatHelp.clear();
    }
    chatPane.setModelAndRole(optModel.name, optRole.text.toString());
    chatHelp.setModelAndRole(optModel.name, optHelp.text.toString());
    if (!query.toString().isEmpty()) {
      chatPane.add(Role.USER, query.toString());
      chatPane.buildNow();
      chatHelp.add(Role.USER, query.toString());
      chatHelp.buildNow();
      query.clear();
      Manipulate.update(DualChatProvider.this);
    }
    return jSplitPane;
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
    new DualChatProvider().runStandalone();
  }
}
