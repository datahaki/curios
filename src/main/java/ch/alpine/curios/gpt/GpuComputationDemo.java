// code by jph
package ch.alpine.curios.gpt;

import ai.djl.Device;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import ai.djl.ndarray.types.Shape;
import ch.alpine.bridge.pro.VoidProvider;

enum GpuComputationDemo implements VoidProvider {
  INSTANCE;

  @Override
  public Void runStandalone() {
    System.setProperty("PYTORCH_VERSION", "2.5.1");
    System.setProperty("PYTORCH_FLAVOR", "cu124");
//    System.setProperty("PYTORCH_FLAVOR", "cu124");
    System.setProperty("ai.djl.pytorch.num_interop_threads", "4");
    System.setProperty("ai.djl.pytorch.num_threads", "8");
    try (NDManager manager = NDManager.newBaseManager(Device.gpu())) {
      NDArray matrixA = manager.create(new float[] { 1.0f, 2.0f, 3.0f, 4.0f }, new Shape(2, 2));
      NDArray matrixB = manager.create(new float[] { 5.0f, 6.0f, 7.0f, 8.0f }, new Shape(2, 2));
      NDArray result = matrixA.matMul(matrixB);
      System.out.println("Result: " + result);
    }
    return null;
  }

  static void main() {
    INSTANCE.runStandalone();
  }
}
