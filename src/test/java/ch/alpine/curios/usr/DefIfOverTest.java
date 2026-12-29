// code by jph
package ch.alpine.curios.usr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DefIfOverTest {
  interface DefIf {
    default int here() {
      return 3_14;
    }
  }

  static class Here implements DefIf {
    @Override
    public final int here() {
      return DefIf.super.here();
    }
  }

  @Test
  void test() {
    assertEquals(new Here().here(), 3_14);
  }
}
