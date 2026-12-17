package ch.alpine.curios.geo.reg;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.qty.Timing;

class GeoBoundariesTest {
  @Test
  void test() {
    Timing t = Timing.started();
    GeoBoundaries.ADM0.countries().forEach(s->{});
    IO.println(t.seconds());
    GeoBoundaries.ADM0.countries().forEach(s->{});
    IO.println(t.seconds());
  }
}
