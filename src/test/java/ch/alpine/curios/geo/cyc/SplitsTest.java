// code by jph
package ch.alpine.curios.geo.cyc;

import org.junit.jupiter.api.Test;

class SplitsTest {
  @Test
  void test() {
    for (RouteRecord routeRecord : RouteDatabase.INSTANCE.routeRecords()) {
      Splits.id(routeRecord.localDate());
    }
  }
}
