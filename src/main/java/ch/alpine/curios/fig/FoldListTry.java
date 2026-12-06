// code by jph
package ch.alpine.curios.fig;

import java.util.Objects;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.api.TensorBinaryOperator;
import ch.alpine.tensor.api.TensorUnaryOperator;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/FoldList.html">FoldList</a> */
enum FoldListTry {
  ;
  private static class FoldDigest implements TensorUnaryOperator {
    private final TensorBinaryOperator binaryOperator;
    private Tensor next;

    public FoldDigest(TensorBinaryOperator binaryOperator) {
      this.binaryOperator = binaryOperator;
    }

    @Override
    public Tensor apply(Tensor tensor) {
      return next = Objects.isNull(next) //
          ? tensor.copy()
          : binaryOperator.apply(next, tensor);
    }
  }

  /** <pre>
   * FoldList[f, {a, b, c, ...}] gives {a, f[a, b], f[f[a, b], c], ...}
   * </pre>
   * 
   * @param binaryOperator
   * @param tensor must not be a {@link Scalar}
   * @return see description above */
  public static Tensor of(TensorBinaryOperator binaryOperator, Tensor tensor) {
    return TensorMap.of(new FoldDigest(binaryOperator), tensor);
  }
}
