// code by jph
package ch.alpine.curios.speed;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.tensor.qty.Quantity;

class TensorContestsTest {
  @ParameterizedTest
  @EnumSource
  void test(TensorContests tensorContests) {
    ComputeContestShow.create(tensorContests, Quantity.of(0.1, "s"));
  }
}
