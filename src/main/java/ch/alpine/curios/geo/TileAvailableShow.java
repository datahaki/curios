// code by jph
package ch.alpine.curios.geo;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.DensityPlot;
import ch.alpine.bridge.geo.TileImageCache;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.math.SI;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.api.ScalarBinaryOperator;
import ch.alpine.tensor.col.ColorDataGradients;

@ReflectionMarker
class TileAvailableShow extends ShowManipulate {
  public TileServers tileServers = TileServers.OpenStreetMap;
  public ColorDataGradients cdg = ColorDataGradients.ALPINE;
  public Scalar renderTimeTarget = SI.SECONDS.equipWithUnit(0.5);

  @Override
  protected Show getShow() {
    TileImageCache tileImageCache = tileServers.tileImageCache();
    ScalarBinaryOperator sbo = (lon, lat) -> RealScalar.of(ZAvailable.at(tileImageCache, Tensors.of(lon, lat), tileServers.z_max()));
    DensityPlot densityPlot = DensityPlot.of(sbo, TilePixel.CBB, cdg);
    densityPlot.setRenderTimeTarget(renderTimeTarget);
    densityPlot.setPlotPoints(10);
    densityPlot.set(PlotOption.STRICT, true);
    Show show = new Show();
    show.add(densityPlot);
    return show;
  }

  static void main() {
    new TileAvailableShow().runStandalone();
  }
}
