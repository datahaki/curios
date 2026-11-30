// code by jph
package ch.alpine.curios.ref;

import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.IntStream;

import javax.swing.JComponent;

import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.awt.TextAlign;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class UnicodeViewer implements ManipulateProvider {
  @FieldSelectionCallback("dynamic")
  public String hex = "27";
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 40);
  public Color color = Color.DARK_GRAY;

  @ReflectionMarker
  public List<String> dynamic() {
    int i = parse();
    return IntStream.range(i - 2, i + 3) //
        .filter(j -> 0 <= j) //
        .mapToObj(k -> HexFormat.of().toHexDigits((byte) k)) //
        .toList();
  }

  public Point grid(int x, int y) {
    int size = font.getSize() * 5 / 4;
    return new Point((x + 2) * size, (y + 2) * size);
  }

  private int parse() {
    return Integer.parseInt(hex, 16);
  }

  private final JComponent jComponent = new JComponent() {
    @Override
    protected void paintComponent(Graphics graphics) {
      RenderQuality.setQuality(graphics);
      graphics.setColor(Color.BLACK);
      for (int i = 0; i < 16; ++i) {
        TextAlign.CENTER.draw(graphics, "_" + HexFormat.of().toHexDigits((byte) i).substring(1), grid(i, -1));
        TextAlign.CENTER.draw(graphics, HexFormat.of().toHexDigits((byte) i).substring(1) + "_", grid(-1, i));
      }
      graphics.setColor(color);
      graphics.setFont(font);
      int ofs = parse() * 256;
      for (int i = 0; i < 16; ++i)
        for (int j = 0; j < 16; ++j) {
          int res = ofs + i * 16 + j;
          char chr = (char) res;
          TextAlign.CENTER.draw(graphics, "" + chr, grid(j, i));
        }
    }
  };

  @Override
  public Container getContainer() {
    return jComponent;
  }

  static void main() {
    new UnicodeViewer().runStandalone();
  }
}
