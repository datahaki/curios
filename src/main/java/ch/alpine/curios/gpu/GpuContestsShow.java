// code by jph
package ch.alpine.curios.gpu;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.curios.speed.ComputeContest;
import ch.alpine.curios.speed.ComputeContestShow;

@ReflectionMarker
class GpuContestsShow extends ComputeContestShow {
  public GpuContests gpuContests = GpuContests.MAT_MAT;

  @Override
  protected ComputeContest computeContest() {
    return gpuContests;
  }

  static void main() {
    new GpuContestsShow().runStandalone();
  }
}
