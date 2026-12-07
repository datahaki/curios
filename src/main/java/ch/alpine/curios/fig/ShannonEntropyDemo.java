// code by jph
package ch.alpine.curios.fig;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.num.ShannonEntropy;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class ShannonEntropyDemo extends ShowManipulate {
  @Override
  public Show getShow() {
    Show show = new Show();
    Clip clip = Clips.unit();
    show.add(Plot.of(ShannonEntropy.BITS, clip, PlotOption.STRICT)).setLabel("bits");
    show.add(Plot.of(ShannonEntropy.NATS, clip, PlotOption.STRICT)).setLabel("nats");
    show.setAspectRatioOne();
    return show;
  }

  static void main() {
    new ShannonEntropyDemo().runStandalone();
  }
}
