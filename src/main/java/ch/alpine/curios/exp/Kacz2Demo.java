// code by jph
package ch.alpine.curios.exp;

import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.mat.re.KaczmarzIteration;
import ch.alpine.tensor.nrm.Vector2Norm;
import ch.alpine.tensor.sca.N;
import ch.alpine.tensor.sca.exp.Log10;

@ReflectionMarker
class Kacz2Demo extends ShowManipulate {
  @Override
  protected Show getShow() {
    Tensor matrix = Tensors.fromString("{{3,2,1,0},{2,4,2,3}}");
    Tensor b = Tensors.vector(4, 7).maps(N.DOUBLE);
    Show show = new Show();
    int n = 30;
    {
      KaczmarzIteration kaczmarzIteration = new KaczmarzIteration(matrix, b);
      Tensor points = Tensors.empty();
      for (int i = 0; i < n; ++i) {
        Tensor x = kaczmarzIteration.refine();
        Scalar err = Vector2Norm.of(matrix.dot(x).subtract(b));
        // System.out.println(x);
        points.append(Tensors.of(RealScalar.of(i), err));
      }
      points.set(Log10.FUNCTION, Tensor.ALL, 1);
      show.add(ListPlot.of(points)).setLabel("ordered");
    }
    {
      KaczmarzIteration kaczmarzIteration = new KaczmarzIteration(matrix, b);
      Tensor points = Tensors.empty();
      RandomGenerator randomGenerator = ThreadLocalRandom.current();
      for (int i = 0; i < n; ++i) {
        kaczmarzIteration.refine(randomGenerator);
        Tensor x2 = kaczmarzIteration.refine(randomGenerator);
        Scalar err = Vector2Norm.of(matrix.dot(x2).subtract(b));
        points.append(Tensors.of(RealScalar.of(i), err));
      }
      points.set(Log10.FUNCTION, Tensor.ALL, 1);
      show.add(ListPlot.of(points)).setLabel("random");
    }
    return show;
  }

  static void main() {
    new Kacz2Demo().runStandalone();
  }
}
