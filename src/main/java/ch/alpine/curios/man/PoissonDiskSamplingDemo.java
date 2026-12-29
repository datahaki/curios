// code by jph
package ch.alpine.curios.man;

import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.lang.UnicodeString;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.sophus.rsm.PoissonDiskSampling;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.Timing;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class PoissonDiskSamplingDemo extends ShowManipulate {
  public Clip wx = Clips.positive(Quantity.of(10, "m"));
  public Clip wy = Clips.positive(Quantity.of(5, "m"));
  @FieldSlider(showValue = true)
  @FieldClip(min = "0.01", max = "0.3")
  public Scalar r = RealScalar.of(0.1);
  public Scalar attempts = RealScalar.of(10);
  public transient Fuse redo = Fuse.init();

  @Override
  protected Show getShow() {
    Show show = new Show();
    RandomGenerator randomGenerator = ThreadLocalRandom.current();
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of(wx, wy);
    try {
      Scalar rad = r.multiply(wx.length());
      Timing timing = Timing.started();
      Tensor points = new PoissonDiskSampling(cbb, rad, attempts.number().intValue()).generate(randomGenerator);
      // SurfaceMesh surfaceMesh = new SurfaceMesh();
      // surfaceMesh.vrt = points;
      // ReduceMesh reduceMesh = new ReduceMesh(rad);
      // SurfaceMesh mesh = reduceMesh.of(surfaceMesh);
      String string = UnicodeString.of(DecimalForm._3.apply(timing.seconds()));
      show.setShowLabel("found " + points.length() + " points in " + string);
      show.add(ListPlot.of(points));
      // show.add(ListPlot.of(mesh.vrt));
    } catch (Exception exception) {
      show.setShowLabel(exception.getMessage());
      exception.printStackTrace();
    }
    show.setCbbNonDegenerate(cbb);
    show.setAspectRatioOne();
    return show;
  }

  static void main() {
    new PoissonDiskSamplingDemo().runStandalone();
  }
}
