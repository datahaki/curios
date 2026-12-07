// code by jph
package ch.alpine.curios.usr;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Range;

@ReflectionMarker
class JavaIntMathDemo extends ShowManipulate {
  public JavaIntMath JIM = JavaIntMath.CEIL_DIV;

  @Override
  public Show getShow() {
    Show show = new Show();
    Tensor v = Tensor.of(Range.of(-10, 11).stream() //
        .map(Scalar.class::cast) //
        .mapToInt(s -> s.number().intValue()) //
        .mapToObj(i -> Tensors.vector(i, JIM.ibo.applyAsInt(i, 5))));
    show.add(ListPlot.of(v));
    return show;
  }

  static void main() {
    new JavaIntMathDemo().runStandalone();
  }
}
