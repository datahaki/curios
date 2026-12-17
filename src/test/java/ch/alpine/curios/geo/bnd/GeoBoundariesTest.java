// code by jph
package ch.alpine.curios.geo.bnd;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.qty.Timing;

class GeoBoundariesTest {
  @Test
  void test() {
    Timing t = Timing.started();
    AdmGeoBoundaries.ADM0.features().forEach(_ -> {
    });
    IO.println(t.seconds());
    AdmGeoBoundaries.ADM0.features().forEach(_ -> {
    });
    IO.println(t.seconds());
  }
}
