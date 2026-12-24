// code by jph
package ch.alpine.curios.geo.wld;

import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.Optional;

import ch.alpine.bridge.geo.TileImage;
import ch.alpine.bridge.geo.TileImageCache;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.col.ColorFormat;
import ch.alpine.tensor.nrm.Vector2NormSquared;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.sca.Mod;
import ch.alpine.tensor.sca.pow.Sqrt;
import ch.alpine.tensor.sca.tri.ArcSin;
import ch.alpine.tensor.sca.tri.ArcTan;

class GlobePixel {
  private static final Tensor TRANSPARENT = Tensors.vector(0, 0, 0, 0);
  final TileImageCache tileImageCache = TileServers.OpenStreetMap.tileImageCache();
  final int z;
  final Scalar lon_ofs;
  final Mod mod = Mod.function(Pi.TWO, Pi.VALUE.negate());

  public GlobePixel(int z, Scalar lon_ofs) {
    this.z = z;
    this.lon_ofs = lon_ofs;
  }

  Optional<Tensor> lon_lat(Scalar x, Scalar y) {
    Tensor xy = Tensors.of(x, y);
    Scalar n2 = Vector2NormSquared.of(xy);
    if (Scalars.lessThan(n2, RealScalar.ONE)) {
      Scalar lon = ArcTan.of(Sqrt.FUNCTION.apply(RealScalar.ONE.subtract(n2)), x);
      Scalar lat = ArcSin.FUNCTION.apply(y);
      return Optional.of(Tensors.of(lon, lat));
    }
    return Optional.empty();
  }

  Tensor at(Scalar x, Scalar y) {
    Tensor xy = Tensors.of(x, y);
    Scalar n2 = Vector2NormSquared.of(xy);
    if (Scalars.lessThan(n2, RealScalar.ONE)) {
      Scalar lon = ArcTan.of(Sqrt.FUNCTION.apply(RealScalar.ONE.subtract(n2)), x);
      lon = mod.apply(lon.add(lon_ofs));
      Scalar lat = ArcSin.FUNCTION.apply(y);
      // IO.println(Tensors.of(lon, lat));
      Optional<TilePixel> optional = TilePixel.from(z, 256, lon, lat);
      if (optional.isPresent()) {
        TilePixel tilePixel = optional.orElseThrow();
        TileImage tileImage = tileImageCache.getTile(tilePixel.tile());
        if (Objects.nonNull(tileImage)) {
          BufferedImage bufferedImage = tileImage.bufferedImage();
          int rgb = bufferedImage.getRGB(tilePixel.pix(), tilePixel.piy());
          // IO.println(rgba.length);
          Tensor vector = ColorFormat.toVector(rgb);
          // IO.println(vector);
          return vector;
        }
      }
    }
    return TRANSPARENT;
  }
}
