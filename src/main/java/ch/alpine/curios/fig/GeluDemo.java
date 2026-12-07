// code by jph
package ch.alpine.curios.fig;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Ramp;
import ch.alpine.tensor.sca.exp.Gelu;

@ReflectionMarker
class GeluDemo extends ShowManipulate {
  @Override
  public Show getShow() {
    Show show = new Show();
    Clip clip = Clips.absolute(2);
    show.add(Plot.of(Gelu.FUNCTION, clip)).setLabel("Gelu");
    show.add(Plot.of(Gelu.DERIVATIVE, clip)).setLabel("DxGelu");
    show.add(Plot.of(Ramp.FUNCTION, clip)).setLabel("Ramp");
    show.setAspectRatioOne();
    return show;
  }

  static void main() {
    new GeluDemo().runStandalone();
  }
}
