// code by jph1
package ch.alpine.curios.speed;

import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class TensorContestsShow extends ComputeContestShow {
  public TensorContests tensorContests = TensorContests.PREALLOCATE;

  @Override
  protected ComputeContest computeContest() {
    return tensorContests;
  }

  static void main() {
    new TensorContestsShow().runStandalone();
  }
}
