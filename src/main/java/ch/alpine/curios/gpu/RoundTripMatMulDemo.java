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

enum RoundTripMatMulDemo implements VoidProvider {
  INSTANCE;

  @Override
  public Void runStandalone() {
    System.setProperty("PYTORCH_VERSION", "2.7.1");
    System.setProperty("PYTORCH_FLAVOR", "cu128");
    int n = 512;
    int iterations = 50;
    Tensor a = RandomVariate.of(NormalDistribution.standard(), n, n);
    Tensor b = RandomVariate.of(NormalDistribution.standard(), n, n);
    float[][] fa = Primitives.toFloatArray2D(a);
    float[][] fb = Primitives.toFloatArray2D(b);
    try (NDManager base = NDManager.newBaseManager(Device.gpu())) {
      try (NDManager warmMgr = base.newSubManager()) {
        float[] warmOut = warmMgr.create(fa).matMul(warmMgr.create(fb)).toFloatArray();
        if (warmOut.length == 0)
          return null;
      }
      float[] sink = new float[0];
      long startNs = System.nanoTime();
      for (int i = 0; i < iterations; ++i)
        try (NDManager iterMgr = base.newSubManager()) {
          NDArray ga = iterMgr.create(fa);
          NDArray gb = iterMgr.create(fb);
          sink = ga.matMul(gb).toFloatArray();
        }
      double avgMs = ((System.nanoTime() - startNs) / 1e6) / iterations;
      System.out.printf("n=%d roundTrip=%.3f ms sample=%.3f%n",
          n, avgMs, sink.length > 0 ? sink[0] : 0f);
    }
    return null;
  }

  static void main() {
    INSTANCE.runStandalone();
  }
}
