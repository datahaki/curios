// code by gemini
package ch.alpine.curios.gpu;

import ai.djl.Device;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import ai.djl.ndarray.types.DataType;
import ai.djl.ndarray.types.Shape;
import ch.alpine.bridge.pro.VoidProvider;

enum LargeMatMulDemo implements VoidProvider {
  INSTANCE;

  @Override
  public Void runStandalone() {
    System.setProperty("PYTORCH_VERSION", "2.7.1");
    System.setProperty("PYTORCH_FLAVOR", "cu128");
    int n = 4096;
    int iterations = 10;
    Shape shape = new Shape(n, n);
    try (NDManager manager = NDManager.newBaseManager(Device.gpu())) {
      NDArray a = manager.randomUniform(0.0f, 1.0f, shape, DataType.FLOAT32, Device.gpu());
      NDArray b = manager.randomUniform(0.0f, 1.0f, shape, DataType.FLOAT32, Device.gpu());
      float[] sink = a.matMul(b).toFloatArray();
      long startNs = System.nanoTime();
      for (int i = 0; i < iterations; ++i) {
        NDArray c = a.matMul(b);
        sink = c.toFloatArray();
        c.close();
      }
      double elapsedSec = (System.nanoTime() - startNs) / 1e9;
      double avgMs = (elapsedSec / iterations) * 1e3;
      double tflops = (2.0 * n * n * n * iterations) / (elapsedSec * 1e12);
      System.out.printf("n=%d avg=%.2f ms (sink len=%d) %.2f TFLOP/s%n", n, avgMs, sink.length, tflops);
    }
    return null;
  }

  static void main() {
    INSTANCE.runStandalone();
  }
}
