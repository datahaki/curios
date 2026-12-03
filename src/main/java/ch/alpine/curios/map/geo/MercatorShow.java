// code by jph
package ch.alpine.curios.map.geo;

import java.awt.Container;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Round;

@ReflectionMarker
class MercatorShow implements ManipulateProvider {
  @FieldClip(min = "0", max = "19")
  public Integer z = 3;

  @Override
  public Container getContainer() {
    Show show1 = new Show();
    {
      ScalarUnaryOperator suo = s -> RealScalar.of(TilePixel.from(z, 256, s, RealScalar.ZERO).orElseThrow().absY());
      show1.add(Plot.of(suo, TilePixel.LAT_DOMAIN, PlotOption.STRICT));
    }
    Show show2 = new Show();
    {
      Clip interval = Clips.interval(0, Tile.maxExclusive(z) * 256 - 1);
      ScalarUnaryOperator suo = s -> TilePixel.of(z, 256, 0, Round.intValueExact(s)).lon_lat_center().Get(1);
      show2.add(Plot.of(suo, interval, PlotOption.STRICT));
    }
    return ShowGridComponent.of(show1, show2);
  }

  static void main() {
    new MercatorShow().runStandalone();
  }
}
