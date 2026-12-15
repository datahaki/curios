// code by jph1
package ch.alpine.curios.speed;

import java.util.List;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.ref.ann.FieldSelectionArray;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.qty.Quantity;

@ReflectionMarker
class ComputeContestsHost extends ShowManipulate {
  public TensorComputeContests tensorComputeContests = TensorComputeContests.PREALLOCATE;
  @FieldSelectionCallback("here")
  public Integer test = 3;
  @FieldSelectionArray({ "1[s]", "2[s]", "5[s]", "10[s]" })
  public Scalar timeout = Quantity.of(2, "s");
  public transient Fuse recompute = Fuse.init();

  @Override
  protected Show getShow() {
    recompute.getAndClear();
    return StaticHelper.runAndShow(tensorComputeContests, timeout);
  }

  public List<Integer> here() {
    return List.of(2, 3);
  }

  static void main() {
    new ComputeContestsHost().runStandalone();
  }
}
