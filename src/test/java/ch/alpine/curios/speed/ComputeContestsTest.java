package ch.alpine.curios.speed;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.tensor.qty.Quantity;

class ComputeContestsTest {
  @ParameterizedTest
  @EnumSource
  void test(TensorComputeContests computeContests) {
    StaticHelper.runAndShow(computeContests, Quantity.of(0.1, "s"));
  }
}
