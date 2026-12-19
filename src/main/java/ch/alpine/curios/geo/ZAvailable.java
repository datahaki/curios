// code by jph
package ch.alpine.curios.geo;

import java.util.Optional;

import ch.alpine.bridge.geo.TileImageCache;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.tensor.Tensor;

enum ZAvailable {
  ;
  public static int at(TileImageCache tileImageCache, Tensor lon_lat_center, int z_max) {
    for (int z = 0; z <= z_max; ++z) {
      Optional<TilePixel> optional = TilePixel.from(z, 256, lon_lat_center);
      if (optional.isPresent()) {
        boolean availableOffline = tileImageCache.isAvailableOffline(optional.orElseThrow().tile());
        if (!availableOffline)
          return z - 1;
      } else
        break;
    }
    return -1;
  }

  public static int at(TileImageCache tileImageCache, Tensor lon_lat_center, int z_now, int z_max) {
    for (int z = z_now; z <= z_max; ++z) {
      Optional<TilePixel> optional = TilePixel.from(z, 256, lon_lat_center);
      if (optional.isPresent()) {
        boolean availableOffline = tileImageCache.isAvailableOffline(optional.orElseThrow().tile());
        if (!availableOffline)
          return Math.max(z_now, z - 1);
      } else
        break;
    }
    return z_now;
  }
}
