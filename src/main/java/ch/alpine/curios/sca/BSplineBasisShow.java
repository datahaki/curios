// code by jph
package ch.alpine.curios.sca;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ShowManipulate;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.itp.BSplineBasis;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

class BSplineBasisShow extends ShowManipulate {
  @FieldClip(min = "0", max = "20")
  public Integer max_degree = 6;

  @Override
  public Show getShow() {
    Clip clip = Clips.absolute(Rational.of(max_degree + 1, 2));
    Show show = new Show();
    show.setShowLabel("BSplineBasis");
    show.setAspectRatioOne();
    for (int d = 0; d <= max_degree; ++d) {
      Showable showable = show.add(Plot.of(BSplineBasis.of(d), clip));
      showable.setLabel("deg " + d);
    }
    return show;
  }

  static void main() {
    new BSplineBasisShow().runStandalone();
  }
}
