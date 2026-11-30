// code by jph
package ch.alpine.curios.man;

import java.awt.Container;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.plt.ListDiscretePlot;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.win.WindowSampler;
import ch.alpine.sophis.win.HalfWindowSampler;
import ch.alpine.sophis.win.UniformWindowSampler;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.win.WindowFunctions;

@ReflectionMarker
public class WindowFunctionsDemo implements ManipulateProvider {
  public WindowFunctions wf = WindowFunctions.BARTLETT;
  @FieldClip(min = "1", max = "100")
  public Integer res = 6;
  public Boolean half = false;

  @Override
  public Container getContainer() {
    ScalarUnaryOperator suo = wf.get();
    Clip clip = Clips.absolute(RealScalar.of(0.6));
    Show show = new Show();
    show.add(Plot.of(suo, clip));
    WindowSampler sampler = half //
        ? new HalfWindowSampler(suo)
        : new UniformWindowSampler(suo);
    Tensor px = sampler.domain(res);
    Tensor py = sampler.apply(res);
    show.add(ListLinePlot.of(px, py)).setLabel("skip 1/2: " + sampler.skipHalf());
    show.add(ListPlot.of(px, py));
    show.add(ListDiscretePlot.of(px, px.maps(suo)));
    show.setShowLabel(sampler.toString());
    show.setCbb(CoordinateBoundingBox.of(clip, Clips.interval(-0.2, 1.1)));
    show.setAspectRatioOne();
    return ShowGridComponent.of(show);
  }

  static void main() {
    new WindowFunctionsDemo().runStandalone();
  }
}
