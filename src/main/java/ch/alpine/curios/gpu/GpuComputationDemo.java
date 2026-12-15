// code by jph
package ch.alpine.curios.gpu;

import ai.djl.Device;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import ai.djl.ndarray.types.Shape;
import ch.alpine.bridge.pro.VoidProvider;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.ArrayReshape;
import ch.alpine.tensor.io.MatrixForm;
import ch.alpine.tensor.io.Primitives;

enum GpuComputationDemo implements VoidProvider {
  INSTANCE;

  @Override
  public Void runStandalone() {
    System.setProperty("PYTORCH_VERSION", "2.7.1");
    System.setProperty("PYTORCH_FLAVOR", "cu128");
    IO.println("all properties set");
    try (NDManager manager = NDManager.newBaseManager(Device.gpu())) {
      IO.println("manager " + manager);
      Tensor vectorA = Tensors.vector(1, 2, 3, 4, 5, 6);
      Tensor tensorA = ArrayReshape.of(vectorA, 3, 2);
      Tensor vectorB = Tensors.vector(5, 6, 7, 8);
      Tensor tensorB = ArrayReshape.of(vectorB, 2, 2);
      float[] floatArrayA = Primitives.toFloatArray(vectorA);
      float[] floatArrayB = Primitives.toFloatArray(vectorB);
      NDArray matrixA = manager.create(floatArrayA, new Shape(3, 2));
      NDArray matrixB = manager.create(floatArrayB, new Shape(2, 2));
      NDArray result = matrixA.matMul(matrixB);
      System.out.println("Result: " + result);
      IO.println(MatrixForm.of(tensorA.dot(tensorB)));
    }
    return null;
  }

  static void main() {
    INSTANCE.runStandalone();
  }
}
