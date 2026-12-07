// code by jph
package ch.alpine.curios.gal;

import java.awt.Container;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.plt.ImagePlot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Rescale;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.ext.Jpeg;
import ch.alpine.tensor.fft.FourierDCT;
import ch.alpine.tensor.io.ImageFormat;
import ch.alpine.tensor.io.Import;
import ch.alpine.tensor.sca.Floor;

@ReflectionMarker
class JpegStuff implements ManipulateProvider {
  @FieldClip(min = "1", max = "8")
  public Integer z = 6;

  @Override
  public Container getContainer() {
    List<Show> list = new ArrayList<>();
    Tensor image = Rescale.of(FourierDCT._1.matrix(1 << z)).maps(ColorDataGradients.HUE).maps(Floor.FUNCTION);
    // Tensor image = RandomVariate.of(UniformDistribution.unit(30), 10, 20).map(ColorDataGradients.HUE).map(Floor.FUNCTION);
    final BufferedImage bufferedImage = ImageFormat.of(image);
    try {
      Path path = Files.createTempFile(JpegStuff.class.getSimpleName(), ".jpg");
      IO.println(path);
      Jpeg.put(bufferedImage, path, 1f);
      {
        Show show = new Show();
        show.add(ImagePlot.of(bufferedImage));
        list.add(show);
      }
      {
        Tensor tensor = Import.of(path);
        Show show = new Show();
        BufferedImage restore = ImageFormat.of(tensor);
        show.add(ImagePlot.of(restore));
        list.add(show);
      }
      {
        BufferedImage filter = new AffineTransformOp(new AffineTransform(), AffineTransformOp.TYPE_NEAREST_NEIGHBOR).filter( //
            bufferedImage, //
            new BufferedImage( //
                bufferedImage.getWidth(), //
                bufferedImage.getHeight(), //
                BufferedImage.TYPE_3BYTE_BGR));
        Show show = new Show();
        show.add(ImagePlot.of(filter));
        list.add(show);
      }
      {
        BufferedImage filter = new AffineTransformOp(new AffineTransform(), AffineTransformOp.TYPE_NEAREST_NEIGHBOR).filter( //
            bufferedImage, //
            new BufferedImage( //
                bufferedImage.getWidth(), //
                bufferedImage.getHeight(), //
                BufferedImage.TYPE_INT_BGR));
        Show show = new Show();
        show.add(ImagePlot.of(filter));
        list.add(show);
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return ShowGridComponent.of(list);
  }

  static void main() {
    new JpegStuff().runStandalone();
  }
}
