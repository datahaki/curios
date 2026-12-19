// code by jph
package ch.alpine.curios.awt;

import java.awt.Container;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JLabel;
import javax.swing.JTextArea;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Text;
import ch.alpine.extern.Cache;
import ch.alpine.extern.HomeDirectory;

@ReflectionMarker
class FontFromFileDemo implements ManipulateProvider {
  public Path path = HomeDirectory.Database.resolve("");
  public Text text = new Text("Hello Calligraphy!");
  public Integer size = 24;
  private final Cache<Path, Font> cache = Cache.of(this::compute, 10);

  private Font compute(Path path) {
    // 1. Point to your downloaded OTF file
    File file = path.toFile();
    // 2. Create the Font object (0 indicates Font.TRUETYPE_FONT,
    // which despite the name, handles OpenType-CFF/Cubic files perfectly in modern Java)
    try {
      return Font.createFont(Font.TRUETYPE_FONT, file);
    } catch (FontFormatException e) {
      e.printStackTrace();
    } catch (IOException e) {
      e.printStackTrace();
    }
    return new Font(Font.DIALOG, Font.PLAIN, 12);
  }

  @Override
  public Container getContainer() {
    if (Files.isRegularFile(path)) {
      Font font = cache.apply(path);
      GraphicsEnvironment graphicsEnvironment = GraphicsEnvironment.getLocalGraphicsEnvironment();
      graphicsEnvironment.registerFont(font);
      font = font.deriveFont((float) size);
      JTextArea label = new JTextArea(text.toString());
      label.setFont(font);
      return label;
    }
    return new JLabel("select a font file");
  }

  static void main() {
    new FontFromFileDemo().runStandalone();
  }
}
