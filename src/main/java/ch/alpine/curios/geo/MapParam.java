// code by jph
package ch.alpine.curios.geo;

import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;

/** important class to restore */
@ReflectionMarker
public class MapParam {
  private static final TilePixel DEFAULT = new TilePixel(new Tile(0, 0, 0), 256, 128, 128);

  private static Tensor encode(TilePixel tilePixel) {
    return Tensors.of( //
        RealScalar.of(tilePixel.tile().z()), //
        RealScalar.of(tilePixel.wid()), //
        tilePixel.lon_lat_center());
  }

  public Tensor center = encode(DEFAULT);

  public TilePixel load() {
    try {
      return TilePixel.from( //
          center.Get(0).number().intValue(), // z
          center.Get(1).number().intValue(), // wid
          center.get(2)).orElseThrow();
    } catch (Exception e) {
      return DEFAULT;
    }
  }

  public void save(TilePixel tilePixel) {
    center = encode(tilePixel);
  }
}
