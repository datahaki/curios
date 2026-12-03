// code by jph
package ch.alpine.curios.fig;

import java.awt.Color;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JOptionPane;

import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowComponent;
import ch.alpine.bridge.fig.plt.ImagePlot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Array;
import ch.alpine.tensor.alg.Flatten;
import ch.alpine.tensor.alg.Join;
import ch.alpine.tensor.api.ScalarTensorFunction;
import ch.alpine.tensor.col.ColorDataGradient;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.col.LinearColorDataGradient;
import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.img.Raster;
import ch.alpine.tensor.io.Export;
import ch.alpine.tensor.io.ImageFormat;

/** export of available {@link ColorDataGradients} to a single image */
@ReflectionMarker
class ColorDataGradientsDemo implements ManipulateProvider {
  private static final Scalar TFF = RealScalar.of(255);
  private final ShowComponent showComponent = new ShowComponent();
  private final Tensor res;
  public Fuse export = Fuse.init();

  public ColorDataGradientsDemo() {
    int spa = 0;
    int hei = 15 + spa;
    int wid = 256 - 15;
    int sep = 142 + 15;
    Tensor array = Array.of(list -> RealScalar.of(list.get(1)), hei - spa, wid);
    Tensor image = Tensors.empty();
    Tensor white = Array.of(_ -> TFF, hei - spa, sep, 4);
    List<ColorDataGradient> list = Arrays.stream(ColorDataGradients.values()).collect(Collectors.toList());
    if (list.size() % 2 == 1)
      list.add(LinearColorDataGradient.of(Tensors.fromString("{{255,255,255,255}}")));
    for (ScalarTensorFunction cdf : list) {
      image.append(Join.of(1, Raster.of(array, cdf), white));
      image.append(Array.zeros(spa, 256 + sep, 4));
    }
    image = Flatten.of(image, 1);
    {
      BufferedImage bufferedImage = ImageFormat.of(image);
      Graphics2D graphics = bufferedImage.createGraphics();
      RenderQuality.setQuality(graphics);
      int piy = -3 - spa;
      graphics.setColor(Color.BLACK);
      for (ColorDataGradients cdg : ColorDataGradients.values()) {
        piy += hei;
        String string = cdg.name();
        graphics.drawString(string, wid + 2, piy);
      }
      graphics.dispose();
      image = ImageFormat.from(bufferedImage);
    }
    int half = image.length() / 2;
    Tensor top = image.extract(0, half);
    Tensor bot = image.extract(half, image.length());
    res = Join.of(1, top, bot);
    Show show = new Show();
    show.add(ImagePlot.of(ImageFormat.of(res)));
    showComponent.setShow(show);
  }

  @Override
  public Container getContainer() {
    if (export.getAndClear())
      try {
        Path path = HomeDirectory.Pictures.resolve(ColorDataGradients.class.getSimpleName().toLowerCase() + ".png");
        Export.of(path, res);
        JOptionPane.showMessageDialog(showComponent, "exported\n" + path);
      } catch (IOException ioException) {
        ioException.printStackTrace();
      }
    return showComponent;
  }

  static void main() {
    new ColorDataGradientsDemo().runStandalone();
  }
}
