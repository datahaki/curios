// code by jph
package ch.alpine.curios.col;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ImagePlot;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Range;
import ch.alpine.tensor.col.ColorDataIndexed;
import ch.alpine.tensor.img.ImageResize;
import ch.alpine.tensor.io.ImageFormat;

@ReflectionMarker
class HueColorBlocksDemo extends ShowManipulate {
  public Integer max = 10;
  @FieldClip(min = "1", max = "10")
  public Integer sep = 5;

  @Override
  public Show getShow() {
    ColorDataIndexed colorDataIndexed = HueColorBlocks.of(max, sep);
    Tensor tensor = Tensors.of(Range.of(0, colorDataIndexed.length())).maps(colorDataIndexed);
    Show show = new Show();
    show.add(ImagePlot.of(ImageFormat.of(tensor), ImageResize.DEGREE_0));
    return show;
  }

  static void main() {
    new HueColorBlocksDemo().runStandalone();
  }
}
