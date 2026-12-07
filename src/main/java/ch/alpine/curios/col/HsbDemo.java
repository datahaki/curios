// code by jph
package ch.alpine.curios.col;

import java.awt.Color;
import java.awt.Container;
import java.awt.Font;

import javax.swing.JTextArea;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.Throw;
import ch.alpine.tensor.ext.Hue;

@ReflectionMarker
class HsbDemo implements ManipulateProvider {
  private final JTextArea jTextArea = new JTextArea();
  public Color color = Color.RED;

  public HsbDemo() {
    jTextArea.setFont(new Font(Font.DIALOG, Font.PLAIN, 16));
  }

  @Override
  public Container getContainer() {
    float[] rgBtoHSB = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
    Tensor vectorFloat = Tensors.vectorFloat(rgBtoHSB);
    Color color2 = Hue.of(rgBtoHSB[0], rgBtoHSB[1], rgBtoHSB[2], color.getAlpha() / 255.0);
    String s = "";
    s += vectorFloat + "\n";
    s += color2 + "\n";
    s += color + "\n";
    Throw.unless(color.equals(color2));
    int rgba = Color.HSBtoRGB(rgBtoHSB[0], rgBtoHSB[1], rgBtoHSB[2]);
    Color color3 = new Color(rgba);
    s += color3 + "\n";
    jTextArea.setText(s);
    return jTextArea;
  }

  static void main() {
    new HsbDemo().runStandalone();
  }
}
