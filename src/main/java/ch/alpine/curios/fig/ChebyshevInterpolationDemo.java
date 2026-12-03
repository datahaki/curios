// code by jph
package ch.alpine.curios.fig;

import java.awt.BasicStroke;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ShowManipulate;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.ply.ChebyshevInterpolation;
import ch.alpine.tensor.sca.ply.Polynomial;

@ReflectionMarker
class ChebyshevInterpolationDemo extends ShowManipulate {
  public Tensor coeffs = Tensors.vector(3, .2, .3, -1);
  public Clip clip = Clips.absoluteOne();
  public Integer max_degree = 6;

  @Override
  public Show getShow() {
    Polynomial f = Polynomial.of(coeffs);
    Show show = new Show();
    show.setShowLabel("ChebyshevInterpolation");
    Showable showable = show.add(Plot.of(f, clip));
    showable.setStroke(new BasicStroke(7));
    for (int degree = 1; degree <= max_degree; ++degree) {
      ScalarUnaryOperator suo = ChebyshevInterpolation.of(f, degree);
      Showable showable2 = show.add(Plot.of(suo, clip));
      showable2.setLabel("deg " + degree);
    }
    return show;
  }

  static void main() {
    new ChebyshevInterpolationDemo().runStandalone();
  }
}
