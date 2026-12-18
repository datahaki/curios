// code by jph
package ch.alpine.curios.fig;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.var.VariogramFunctions;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class VariogramFunctionsShow extends ShowManipulate {
  public VariogramFunctions vF = VariogramFunctions.GAUSSIAN;

  @Override
  protected Show getShow() {
    Scalar[] params = { RealScalar.ZERO, RealScalar.of(0.1), Rational.HALF, RealScalar.ONE, RealScalar.TWO };
    Show show = new Show();
    Clip clipx = Clips.interval(0, 2);
    for (Scalar param : params)
      try {
        ScalarUnaryOperator suo = vF.of(param);
        show.add(Plot.of(suo, Clips.interval(0, 2), PlotOption.STRICT)).setLabel(suo.toString());
      } catch (Exception exception) {
        exception.printStackTrace();
        // System.out.println("doesnt work: "+variograms);
      }
    show.setCbbNonDegenerate(CoordinateBoundingBox.of(clipx, Clips.interval(-0.3, 2)));
    return show;
  }

  static void main() {
    new VariogramFunctionsShow().runStandalone();
  }
}
