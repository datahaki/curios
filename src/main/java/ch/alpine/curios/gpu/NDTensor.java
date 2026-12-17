// code by jph
package ch.alpine.curios.gpu;

import java.nio.FloatBuffer;
import java.util.List;

import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import ai.djl.ndarray.types.DataType;
import ai.djl.ndarray.types.Shape;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.io.Primitives;

public enum NDTensor {
  ;
  public static Shape shape(List<Integer> list) {
    return new Shape(list.stream().mapToLong(i -> i).toArray());
  }

  public static Shape shape(Tensor tensor) {
    return shape(Dimensions.of(tensor));
  }

  public static NDArray create(NDManager ndManager, Tensor tensor) {
    Dimensions dimensions = new Dimensions(tensor);
    FloatBuffer floatBuffer = Primitives.toFloatBuffer(tensor, dimensions);
    return ndManager.create(floatBuffer, shape(dimensions.list()), DataType.FLOAT32);
  }
}
