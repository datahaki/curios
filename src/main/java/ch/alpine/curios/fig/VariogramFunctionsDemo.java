// code by jph
package ch.alpine.curios.fig;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.var.VariogramFunctions;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class VariogramFunctionsDemo extends ShowManipulate {
  public VariogramFunctions vF = VariogramFunctions.GAUSSIAN;
  @FieldSlider
  @FieldClip(min = "0", max = "2")
  public Scalar param = RealScalar.ONE;

  @Override
  protected Show getShow() {
    Show show = new Show();
    Clip clipx = Clips.interval(0, 2);
    try {
      ScalarUnaryOperator suo = vF.of(param);
      show.add(Plot.of(suo, Clips.interval(0, 2), PlotOption.STRICT)).setLabel(suo.toString());
    } catch (Exception exception) {
      // System.out.println("doesnt work: "+variograms);
    }
    show.setCbbNonDegenerate(CoordinateBoundingBox.of(clipx, Clips.interval(-0.3, 2)));
    return show;
  }

  static void main() {
    new VariogramFunctionsDemo().runStandalone();
  }
}
