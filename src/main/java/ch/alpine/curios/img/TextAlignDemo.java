// code by jph
package ch.alpine.curios.img;

import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;

import javax.swing.JComponent;

import ch.alpine.bridge.awt.AwtUtil;
import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.awt.TextAlign;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class TextAlignDemo implements ManipulateProvider {
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 16);
  public Color color = Color.DARK_GRAY;
  public String string = "text";
  public TextAlign textAlign = TextAlign.CENTER;
  public Boolean backgnd = true;
  final JComponent jComponent = new JComponent() {
    @Override
    protected void paintComponent(Graphics graphics) {
      Point point = AwtUtil.center(getSize());
      RenderQuality.setQuality(graphics);
      graphics.setFont(font);
      if (backgnd) {
        graphics.setColor(new Color(128, 128, 128, 64));
        for (TextAlign ta : TextAlign.values())
          ta.draw(graphics, string, point);
      }
      graphics.setColor(Color.RED);
      graphics.drawRect(point.x - 1, point.y - 1, 2, 2);
      graphics.setColor(Color.BLUE);
      graphics.fillRect(point.x, point.y, 1, 1);
      graphics.setColor(color);
      textAlign.draw(graphics, string, point);
    }
  };

  @Override
  public Container getContainer() {
    return jComponent;
  }

  static void main() {
    new TextAlignDemo().runStandalone();
  }
}
