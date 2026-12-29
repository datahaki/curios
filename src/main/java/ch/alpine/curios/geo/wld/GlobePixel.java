// code by jph, gemini
package ch.alpine.curios.geo.wld;

import java.util.Objects;
import java.util.Optional;

import ch.alpine.bridge.geo.TileImage;
import ch.alpine.bridge.geo.TileImageCache;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.sophis.api.GeoPosition;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.col.ColorFormat;
import ch.alpine.tensor.sca.pow.Sqrt;

class GlobePixel {
  private static final int TRANSPARENT = 0;
  private final TileImageCache tileImageCache = TileServers.OpenStreetMap.tileImageCache();
  private final int tile_z;
  private Tensor rotate;

  public GlobePixel(int tile_z, Scalar lon_ofs, Scalar lat_ofs) {
    this.tile_z = tile_z;
    rotate = GeoPosition.rotation(lon_ofs, lat_ofs);
  }

  Optional<Tensor> lon_lat(Scalar px, Scalar py) {
    Scalar x2 = px.multiply(px);
    Scalar y2 = py.multiply(py);
    Scalar n2 = x2.add(y2);
    if (Scalars.lessThan(n2, RealScalar.ONE)) {
      Scalar pz = Sqrt.FUNCTION.apply(RealScalar.ONE.subtract(n2));
      Tensor xyz = Tensors.of(px, py, pz);
      Tensor res = rotate.dot(xyz);
      return Optional.of(GeoPosition.toLonLat(res));
    }
    return Optional.empty();
  }

  int rgbaAt(Scalar x, Scalar y) {
    Optional<Tensor> coords = lon_lat(x, y);
    if (coords.isEmpty())
      return TRANSPARENT;
    Tensor lonLat = coords.orElseThrow();
    Optional<TilePixel> optional = TilePixel.from(tile_z, 256, lonLat.Get(0), lonLat.Get(1));
    if (optional.isEmpty())
      return TRANSPARENT;
    TilePixel tilePixel = optional.orElseThrow();
    TileImage tileImage = tileImageCache.getTile(tilePixel.tile());
    // TODO possibly zoom out
    return Objects.isNull(tileImage) //
        ? TRANSPARENT
        : tileImage.bufferedImage().getRGB(tilePixel.pix(), tilePixel.piy());
  }

  Tensor at(Scalar x, Scalar y) {
    return ColorFormat.toVector(rgbaAt(x, y));
  }
}
