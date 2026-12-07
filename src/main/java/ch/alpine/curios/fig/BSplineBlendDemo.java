// code by jph
package ch.alpine.curios.fig;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.UnitVector;
import ch.alpine.tensor.itp.BSplineInterpolation;
import ch.alpine.tensor.itp.Interpolation;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class BSplineBlendDemo extends ShowManipulate {
  @FieldClip(min = "0", max = "10")
  public Integer max_degree = 4;

  @Override
  public Show getShow() {
    Tensor tensor = UnitVector.of(2, 1);
    Show show = new Show();
    show.setShowLabel("BSplineInterpolation");
    for (int degree = 0; degree <= max_degree; ++degree) {
      Interpolation interpolation = BSplineInterpolation.of(degree, tensor);
      Showable showable = show.add(Plot.of(interpolation::At, Clips.unit(), PlotOption.STRICT));
      showable.setLabel("degree " + degree);
    }
    return show;
  }

  static void main() {
    new BSplineBlendDemo().runStandalone();
  }
}
