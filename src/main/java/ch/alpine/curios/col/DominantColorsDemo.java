// code by jph
package ch.alpine.curios.col;

import java.awt.Container;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.List;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.plt.ImagePlot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSelectionArray;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.fit.DominantColors;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.img.ImageResize;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.io.ImageFormat;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.opt.nd.NdCenters;
import ch.alpine.tensor.opt.nd.NdCollectNearest;
import ch.alpine.tensor.opt.nd.NdMap;
import ch.alpine.tensor.opt.nd.NdTreeMap;
import ch.alpine.tensor.qty.Timing;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class DominantColorsDemo implements ManipulateProvider {
  public ColorImage colorImage = ColorImage.ib;
  @FieldClip(min = "1", max = "50")
  public Integer k = 6;
  @FieldClip(min = "1", max = "128")
  @FieldSelectionArray({ "8", "16", "32", "64" })
  public Integer quantize = 32;

  @Override
  public Container getContainer() {
    final BufferedImage bufferedImage = colorImage.load();
    final Tensor image = ImageFormat.from(bufferedImage);
    List<Show> list = new LinkedList<>();
    {
      Show show = new Show();
      show.add(ImagePlot.of(bufferedImage));
      list.add(show);
    }
    Clip clip = Clips.positive(255);
    NdMap<Tensor> ndMap = NdTreeMap.of(CoordinateBoundingBox.of(clip, clip, clip, clip));
    {
      Timing timing = Timing.started();
      Tensor tensor = DominantColors.of(image, k, quantize);
      Scalar seconds = timing.seconds();
      Tensor colors = TensorMap.of(rgba -> rgba.maps(Clips.interval(0, 255)), tensor);
      colors.stream().forEach(rgba -> ndMap.insert(rgba, rgba));
      Tensor img = Tensors.of(colors);
      Show show = new Show("duration: " + DecimalForm._4.apply(seconds));
      show.add(ImagePlot.of(ImageFormat.of(img), ImageResize.DEGREE_0));
      list.add(show);
    }
    {
      Show show = new Show();
      Tensor tensor = TensorMap.of(rgba -> NdCollectNearest.of(ndMap, NdCenters.VECTOR_2_NORM.apply(rgba)).location(), image, 2);
      show.add(ImagePlot.of(ImageFormat.of(tensor), ImageResize.DEGREE_0));
      list.add(show);
    }
    return ShowGridComponent.of(list);
  }

  static void main() {
    new DominantColorsDemo().runStandalone();
  }
}
