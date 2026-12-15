// code by jph1
package ch.alpine.curios.speed;

import java.util.List;

import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class ComputeContestsHost2 extends ComputeContestsHost {
  @Override
  public List<Integer> here() {
    return List.of(2, 3, 4, 5);
  }

  static void main() {
    new ComputeContestsHost2().runStandalone();
  }
}
