// code by jph, gemini
package ch.alpine.curios.model.room;

import java.awt.Container;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Path;

import javax.swing.JTabbedPane;

import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.pro.Manipulate;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.bridge.util.Text;
import ch.alpine.curios.model.ChatPane;
import ch.alpine.curios.model.MessageStack;
import ch.alpine.curios.model.OptModel;
import ch.alpine.curios.model.Role;
import ch.alpine.extern.PathName;
import ch.alpine.tensor.io.Export;
import ch.alpine.tensor.io.Import;

// TODO smooth scrolling
@ReflectionMarker
class TabbedChatProvider implements ManipulateProvider {
  private static final int CHATS = 3;
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 14);
  public final OptModel optModel = new OptModel();
  public transient Fuse clear = Fuse.init();
  public Text query = new Text("");
  // ---
  private final ResourceLocator resourceLocator = ResourceLocator.of(TabbedChatProvider.class);
  private final Path path = resourceLocator.resolve(MessageStack.class.getName() + ".object");
  private final ChatPane[] chatPane = new ChatPane[CHATS];
  private final JTabbedPane jTabbedPane = new JTabbedPane();

  private Path filename(int i) {
    PathName pathName = PathName.of(path);
    String combinded = pathName.title() + i + "." + pathName.extension();
    return pathName.parent().resolve(combinded);
  }

  public TabbedChatProvider() {
    for (int i = 0; i < CHATS; ++i) {
      MessageStack messageStack = new MessageStack();
      try {
        messageStack = Import.object(filename(i));
      } catch (Exception exception) {
        System.err.println(exception.getMessage());
      }
      chatPane[i] = new ChatPane(messageStack);
      jTabbedPane.addTab("" + i, chatPane[i].jComponent());
    }
  }

  @Override
  public Container getContainer() {
    for (int i = 0; i < CHATS; ++i)
      chatPane[i].setFontText(font);
    int i = jTabbedPane.getSelectedIndex();
    if (clear.getAndClear())
      chatPane[i].clear();
    if (!query.toString().isEmpty()) {
      chatPane[i].setModel(optModel.name);
      chatPane[i].add(Role.USER, query.toString());
      chatPane[i].buildNext();
      query.clear();
      Manipulate.update(TabbedChatProvider.this);
    }
    return jTabbedPane;
  }

  @Override
  public void windowClosed() {
    for (int i = 0; i < CHATS; ++i) {
      chatPane[i].cancelActiveRequest();
      try {
        Export.object(filename(i), chatPane[i].messageStack());
      } catch (IOException e) {
        e.printStackTrace();
      }
    }
  }

  static void main() {
    new TabbedChatProvider().runStandalone();
  }
}
