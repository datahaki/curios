// code by jph
package ch.alpine.curios.geo.bnd;

import java.awt.Container;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.grd.AxisMercator;
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.PolygonPlot;
import ch.alpine.bridge.fig.plt.StringPlot;
import ch.alpine.bridge.fig.plt.StringPlot.StringItem;
import ch.alpine.bridge.fig.plt.TileBackgroundPlot;
import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.curios.geo.GeoBoundaries;
import ch.alpine.sophis.crv.d2.PolygonArea;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.col.ColorDataIndexed;
import ch.alpine.tensor.col.ColorDataLists;
import ch.alpine.tensor.red.Tally;

@ReflectionMarker
class GeoBoundariesDemo implements ManipulateProvider {
  public ColorDataLists cdl = ColorDataLists._097;
  public final BoundariesParam boundariesParam = new BoundariesParam();

  @Override
  public Container getContainer() {
    Tensor tensor = GeoBoundaries.INSTANCE.cache_apply(boundariesParam.country);
    if (Objects.isNull(tensor)) {
      return new JLabel("country unknown", SwingConstants.CENTER);
    }
    List<Show> list = new ArrayList<>();
    ColorDataIndexed cdi = cdl.cyclic().deriveWithAlpha(128);
    for (Tensor path : tensor) {
      long count = path.stream().distinct().count();
      Map<Tensor, Long> map = Tally.of(path);
      Scalar area = PolygonArea.of(path);
      // ---
      Show show = new Show();
      show.add(TileBackgroundPlot.of(TileServers.OpenStreetMap));
      {
        Showable showable = show.add(PolygonPlot.of(path, PlotOption.FILL));
        int count2 = (int) map.values().stream().distinct().count();
        showable.setColor(cdi.getColor(count2 - 1));
      }
      {
        List<StringItem> text = new LinkedList<>();
        for (Entry<Tensor, Long> entry : map.entrySet()) {
          if (1 < entry.getValue()) {
            show.add(ListPlot.of(Tensors.of(entry.getKey())));
            text.add(StringItem.of(entry.getKey(), "" + entry.getValue()));
          }
        }
        show.add(StringPlot.of(text));
      }
      show.setShowLabel("area=" + area + " " + path.length());
      show.showOptions.axisOptionsY.axisMap = new AxisMercator(new TilePixel(new Tile(6, 5, 7), 256, 0, 0));
      show.showOptions.axisOptionsY.flags.set(AxisOption.INCR, false);
      list.add(show);
    }
    return ShowGridComponent.of(list);
  }

  static void main() {
    new GeoBoundariesDemo().runStandalone();
  }
}
