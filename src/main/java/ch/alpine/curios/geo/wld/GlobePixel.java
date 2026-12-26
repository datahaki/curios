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
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.sca.Mod;
import ch.alpine.tensor.sca.pow.Sqrt;
import ch.alpine.tensor.sca.tri.ArcSin;
import ch.alpine.tensor.sca.tri.ArcTan;

class GlobePixel {
  private static final int TRANSPARENT = 0;
  private static final Mod MOD_LON = Mod.function(Pi.TWO, Pi.VALUE.negate());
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
      Scalar x = res.Get(0);
      Scalar y = res.Get(1);
      Scalar z = res.Get(2);
      Scalar lon = MOD_LON.apply(ArcTan.of(z, x));
      Scalar lat = ArcSin.FUNCTION.apply(y);
      return Optional.of(Tensors.of(lon, lat));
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
