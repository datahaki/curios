// code by jph
package ch.alpine.curios.awt;

import java.awt.Container;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import javax.swing.JLabel;
import javax.swing.JPanel;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.ext.HomeDirectory;

@ReflectionMarker
class FontFromFileDemo implements ManipulateProvider {
  public Path path = HomeDirectory.Database.resolve("");

  @Override
  public Container getContainer() {
    try {
      // 1. Point to your downloaded OTF file
      File fontFile = path.toFile();
      // 2. Create the Font object (0 indicates Font.TRUETYPE_FONT,
      // which despite the name, handles OpenType-CFF/Cubic files perfectly in modern Java)
      // TODO only create once per unique valid path
      Font cubicFont = Font.createFont(Font.TRUETYPE_FONT, fontFile);
      // 3. Register the font with the local Graphics Environment
      GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
      ge.registerFont(cubicFont);
      // 4. Derive a specific size to use on a UI component
      Font customFont = cubicFont.deriveFont(24f);
      // Example Quick UI verification
      JLabel label = new JLabel("Hello Calligraphy!");
      label.setFont(customFont);
      return label;
    } catch (IOException | FontFormatException e) {
      e.printStackTrace();
      System.err.println("Error loading the OTF font file.");
    }
    return new JPanel();
  }

  static void main() {
    new FontFromFileDemo().runStandalone();
  }
}
