// code by jph
package ch.alpine.curios.fig;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ShowManipulate;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.tri.Cosh;
import ch.alpine.tensor.sca.tri.Sinhc;

@ReflectionMarker
class TrigDemo extends ShowManipulate {
  @Override
  public Show getShow() {
    Show show = new Show();
    Clip clip = Clips.absolute(1e-7);
    show.add(Plot.of(Cosh.FUNCTION, clip));
    show.add(Plot.of(Sinhc.FUNCTION, clip));
    return show;
  }

  static void main() {
    new TrigDemo().runStandalone();
  }
}
