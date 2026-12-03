// code by jph
package ch.alpine.curios.geo.bnd;

import java.awt.Color;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.grd.AxisMercator;
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.bridge.fig.plt.PolygonPlot;
import ch.alpine.bridge.fig.plt.TileBackgroundPlot;
import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.curios.geo.GeoBoundaries;
import ch.alpine.sophis.decim.CurveDecimation;
import ch.alpine.sophis.decim.RnCurveDecimation;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;

@ReflectionMarker
class GeoDecimationDemo implements ManipulateProvider {
  public final BoundariesParam boundariesParam = new BoundariesParam();

  @Override
  public Container getContainer() {
    Tensor tensor = GeoBoundaries.INSTANCE.cache_apply(boundariesParam.country);
    if (Objects.isNull(tensor))
      return new JLabel("country unknown", SwingConstants.CENTER);
    Scalar epsilon = boundariesParam.epsilon();
    IO.println(epsilon);
    CurveDecimation curveDecimation = RnCurveDecimation.of(epsilon);
    // ---
    List<Show> list = new ArrayList<>();
    for (Tensor path : tensor) {
      Tensor deci = curveDecimation.apply(path);
      Show show = new Show();
      show.add(TileBackgroundPlot.of(TileServers.OpenStreetMap));
      {
        show.add(PolygonPlot.of(path)).setColor(Color.RED);
        show.add(PolygonPlot.of(deci)).setColor(Color.YELLOW);
      }
      show.setShowLabel(path.length() + " " + deci.length());
      show.showOptions.axisOptionsY.axisMap = new AxisMercator(new TilePixel(new Tile(6, 5, 7), 256, 0, 0));
      show.showOptions.axisOptionsY.flags.set(AxisOption.INCR, false);
      list.add(show);
    }
    return ShowGridComponent.of(list);
  }

  static void main() {
    new GeoDecimationDemo().runStandalone();
  }
}
