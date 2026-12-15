// code by gemini
package ch.alpine.curios.gpu;

import java.util.List;
import java.util.function.Supplier;

import ai.djl.Device;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import ch.alpine.curios.speed.ComputeContest;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.ArrayReshape;
import ch.alpine.tensor.io.Primitives;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.NormalDistribution;
import ch.alpine.tensor.sca.Chop;

enum GpuContests implements ComputeContest {
  MAT_MAT {
    @Override
    public String[] labels() {
      return new String[] { "cpu", "gpu" };
    }

    final Distribution distribution = NormalDistribution.of(0.0, 0.1);

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, n);
      Tensor b = RandomVariate.of(distribution, n, n);
      return List.of( //
          () -> a.dot(b), //
          () -> gpu(a, b));
    }

    static Tensor gpu(Tensor a, Tensor b) {
      float[][] fa = Primitives.toFloatArray2D(a);
      float[][] fb = Primitives.toFloatArray2D(b);
      float[] floatArray = null;
      try (NDManager manager = NDManager.newBaseManager(Device.gpu())) {
        NDArray matrixA = manager.create(fa);
        NDArray matrixB = manager.create(fb);
        NDArray result = matrixA.matMul(matrixB);
        floatArray = result.toFloatArray();
      }
      return ArrayReshape.of(Tensors.vectorFloat(floatArray), fa.length, fa.length);
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._04.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  }
}
