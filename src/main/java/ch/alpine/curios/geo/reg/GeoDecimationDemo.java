// code by jph
package ch.alpine.curios.geo.reg;

import java.awt.Color;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.Shows;
import ch.alpine.bridge.fig.plt.PolygonPlot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.api.GeoPosition;
import ch.alpine.sophis.decim.CurveDecimation;
import ch.alpine.sophus.hs.s.SnManifold;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;

@ReflectionMarker
class GeoDecimationDemo implements ManipulateProvider {
  public final BoundariesParam boundariesParam = new BoundariesParam();

  @Override
  public Container getContainer() {
    Tensor tensor = boundariesParam.cache_apply();
    if (Objects.isNull(tensor))
      return new JLabel("country unknown", SwingConstants.CENTER);
    Scalar epsilon = boundariesParam.epsilon();
    // IO.println(epsilon);
    CurveDecimation curveDecimation = CurveDecimation.of(SnManifold.INSTANCE, epsilon);
    // ---
    List<Show> list = new ArrayList<>();
    for (Tensor path : tensor) {
      Tensor s2p = TensorMap.of(GeoPosition::of, path);
      Tensor sdec = curveDecimation.apply(s2p);
      Tensor deci = TensorMap.of(GeoPosition::toLonLat, sdec);
      Show show = Shows.openStreetMap();
      {
        show.add(PolygonPlot.of(path)).setColor(Color.RED);
        show.add(PolygonPlot.of(deci)).setColor(Color.YELLOW);
      }
      show.setShowLabel(path.length() + " " + deci.length());
      list.add(show);
    }
    return ShowGridComponent.of(list);
  }

  static void main() {
    new GeoDecimationDemo().runStandalone();
  }
}
