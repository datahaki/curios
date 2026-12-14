// code by jph
package ch.alpine.curios.man;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import javax.swing.JComponent;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.ext.ResourceData;
import ch.alpine.tensor.img.ImageResize;

@ReflectionMarker
class ImageResizeDemo implements ManipulateProvider {
  BufferedImage master = ResourceData.bufferedImage("ch/alpine/curios/man/vehicle_c.png");
  @FieldSlider
  @FieldClip(min = "0.1", max = "5")
  public Scalar magnify = RealScalar.of(1);
  private final JComponent jComponent = new JComponent() {
    @Override
    protected void paintComponent(Graphics graphics) {
      int piy = 0;
      for (ImageResize imageResize : ImageResize.values()) {
        BufferedImage bufferedImage = imageResize.of(master, magnify);
        graphics.drawImage(bufferedImage, 0, piy, null);
        piy += bufferedImage.getHeight();
      }
    }
  };

  @Override
  public JComponent getContainer() {
    return jComponent;
  }

  static void main() {
    new ImageResizeDemo().runStandalone();
  }
}
