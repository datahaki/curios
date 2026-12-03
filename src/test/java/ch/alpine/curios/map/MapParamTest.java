// code by jph
package ch.alpine.curios.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TilePixel;

class MapParamTest {
  @Test
  void test() {
    MapParam mapParam = new MapParam();
    TilePixel tilePixel = new TilePixel(new Tile(3, 4, 5), 256, 12, 34);
    mapParam.save(tilePixel);
    TilePixel tilePixel2 = mapParam.load();
    assertEquals(tilePixel, tilePixel2);
  }
}
