// code by jph
package ch.alpine.curios.geo.wld;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;

class GlobePixelTest {
  @Test
  void test() {
    GlobePixel globePixel = new GlobePixel(1, RealScalar.ZERO, RealScalar.ZERO);
    Tensor tensor = globePixel.at(RealScalar.ZERO, RealScalar.ZERO);
    IO.println(tensor);
  }

  @Test
  void testLonLat() {
    GlobePixel globePixel = new GlobePixel(1, RealScalar.ZERO, RealScalar.ZERO);
    Optional<Tensor> optional = globePixel.lon_lat(RealScalar.ZERO, RealScalar.of(0.999));
    IO.println(optional);
  }
}
