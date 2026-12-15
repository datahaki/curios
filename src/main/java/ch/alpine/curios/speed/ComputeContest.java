// code by jph
package ch.alpine.curios.speed;

import java.util.List;
import java.util.function.Supplier;

public interface ComputeContest {
  String[] labels();

  List<Supplier<?>> list(int n);

  default boolean validate(Object... objects) {
    return true;
  }
}
