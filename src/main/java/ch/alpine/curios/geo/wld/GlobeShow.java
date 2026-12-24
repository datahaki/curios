// code by jph
package ch.alpine.curios.geo.wld;

import java.awt.Dimension;
import java.awt.image.BufferedImage;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ImagePlot;
import ch.alpine.bridge.math.Meshgrid;
import ch.alpine.bridge.math.SI;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.io.ImageFormat;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class GlobeShow extends ShowManipulate {
  static final CoordinateBoundingBox CBB = CoordinateBoundingBox.of(Clips.absoluteOne(), Clips.absoluteOne());
  static final CoordinateBoundingBox LLL = CoordinateBoundingBox.of( //
      Clips.absolute(SI.DEGREES.equipWithUnit(90)), //
      Clips.absolute(SI.DEGREES.equipWithUnit(90)));
  public Integer z = 2;
  public Integer res = 100;
  @FieldSlider
  @FieldClip(min = "-5", max = "5")
  public Scalar lon_ofs = RealScalar.of(0);

  @Override
  protected Show getShow() {
    Meshgrid meshgrid = Meshgrid.of(CBB, new Dimension(res, res));
    GlobePixel globePixel = new GlobePixel(z, lon_ofs);
    Tensor image = meshgrid.image(true, globePixel::at);
    BufferedImage bufferedImage = ImageFormat.of(image);
    Show show = new Show();
    ImagePlot imagePlot = ImagePlot.of(bufferedImage, CBB);
    show.add(imagePlot);
    return show;
  }

  static void main() {
    new GlobeShow().runStandalone();
  }
}
