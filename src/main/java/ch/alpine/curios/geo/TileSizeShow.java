// code by jph
package ch.alpine.curios.geo;

import java.util.List;
import java.util.NavigableMap;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;

@ReflectionMarker
class TileSizeShow extends ShowManipulate {
  /** the java lib does not like images with width and height of 65536 */
  @FieldClip(min = "0", max = "19")
  public Integer z = 3;
  public transient Fuse export = Fuse.init();


  @Override
  protected Show getShow() {
    NavigableMap<Long, List<Tile>> map = StaticHelper.CACHE.apply(z).navigableMap(); 
    Show show = new Show();
    Tensor points = Tensor.of(map.entrySet().stream() //
        .filter(e -> 200 <= e.getKey()) //
        .map(e -> Tensors.vector(e.getKey(), e.getValue().size())));
    show.add(ListPlot.of(points));
    return show;
  }

  static void main() {
    new TileSizeShow().runStandalone();
  }
}
