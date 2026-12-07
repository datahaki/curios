// code by jph
package ch.alpine.curios.gal;

import java.awt.Container;
import java.util.LinkedList;
import java.util.List;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.swing.LookAndFeels;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.ply.Chebyshev;

@ReflectionMarker
class ChebyshevUTDemo implements ManipulateProvider {
  @Override
  public Container getContainer() {
    LookAndFeels.autoDetect();
    List<Show> list = new LinkedList<>();
    for (Chebyshev chebyshev : Chebyshev.values()) {
      Show show = new Show();
      show.setShowLabel("Chebyshev " + chebyshev);
      for (int d = 0; d < 5; ++d) {
        ScalarUnaryOperator suo = chebyshev.of(d);
        Showable showable2 = show.add(Plot.of(suo, Clips.absoluteOne()));
        showable2.setLabel("deg " + d);
      }
      list.add(show);
    }
    return ShowGridComponent.of(list);
  }

  static void main() {
    new ChebyshevUTDemo().runStandalone();
  }
}
