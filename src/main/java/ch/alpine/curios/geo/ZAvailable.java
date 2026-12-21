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

  /** @param tileImageCache
   * @param lon_lat_center
   * @param z_min incusive
   * @param z_max incusive
   * @return the greatest zoom level in the closed interval [z_min, z_max]
   * for which tiles are available offline, or z_min if no tiles are available */
  public static int at(TileImageCache tileImageCache, Tensor lon_lat_center, int z_min, int z_max) {
    int z = z_min;
    while (++z <= z_max) {
      Optional<TilePixel> optional = TilePixel.from(z, 256, lon_lat_center);
      if (optional.isPresent()) {
        if (!tileImageCache.isAvailableOffline(optional.orElseThrow().tile()))
          return z - 1;
      } else
        break;
    }
    return Math.min(z, z_max);
  }
}
