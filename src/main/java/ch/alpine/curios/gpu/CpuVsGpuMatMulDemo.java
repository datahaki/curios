// code by gemini
package ch.alpine.curios.gpu;

import ai.djl.Device;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import ch.alpine.bridge.pro.VoidProvider;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.io.Primitives;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.NormalDistribution;

enum CpuVsGpuMatMulDemo implements VoidProvider {
  INSTANCE;

  @Override
  public Void runStandalone() {
    System.setProperty("PYTORCH_VERSION", "2.7.1");
    System.setProperty("PYTORCH_FLAVOR", "cu128");
    int n = 512;
    int iterations = 2;
    Tensor a = RandomVariate.of(NormalDistribution.standard(), n, n);
    Tensor b = RandomVariate.of(NormalDistribution.standard(), n, n);
    float[][] fa = Primitives.toFloatArray2D(a);
    float[][] fb = Primitives.toFloatArray2D(b);
    float[][] cpuOut = Primitives.toFloatArray2D(a.dot(b));
    long cpuStart = System.nanoTime();
    for (int i = 0; i < iterations; ++i)
      cpuOut = Primitives.toFloatArray2D(a.dot(b));
    double cpuMs = ((System.nanoTime() - cpuStart) / 1e6) / iterations;
    try (NDManager manager = NDManager.newBaseManager(Device.gpu())) {
      NDArray ga = manager.create(fa);
      NDArray gb = manager.create(fb);
      NDArray warm = ga.matMul(gb);
      warm.toFloatArray();
      warm.close();
      long gpuStart = System.nanoTime();
      NDArray gc = null;
      for (int i = 0; i < iterations; ++i) {
        if (gc != null)
          gc.close();
        gc = ga.matMul(gb);
      }
      float[] gpuFlat = gc != null ? gc.toFloatArray() : new float[0];
      if (gc != null)
        gc.close();
      double gpuMs = ((System.nanoTime() - gpuStart) / 1e6) / iterations;
      System.out.printf("n=%d CPU=%.3f ms (%.3f) GPU=%.3f ms (%.3f)%n",
          n, cpuMs, cpuOut[0][0], gpuMs, gpuFlat.length > 0 ? gpuFlat[0] : 0f);
    }
    return null;
  }

  static void main() {
    INSTANCE.runStandalone();
  }
}