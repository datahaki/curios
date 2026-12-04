// code by jph
package ch.alpine.curios.fig;

import java.awt.BasicStroke;
import java.awt.Stroke;
import java.util.Random;
import java.util.random.RandomGenerator;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ShowManipulate;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.itp.BSplineInterpolation;
import ch.alpine.tensor.itp.Interpolation;
import ch.alpine.tensor.itp.LanczosInterpolation;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.UniformDistribution;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class BSplineInterpDemo extends ShowManipulate {
  private static final Stroke STROKE = //
      new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[] { 3 }, 0);
  public Integer seed = 0;
  public Integer n = 10;
  @FieldClip(min = "0", max = "10")
  public Integer max_degree = 3;

  @Override
  public Show getShow() {
    RandomGenerator randomGenerator = new Random(seed);
    Tensor tensor = RandomVariate.of(UniformDistribution.unit(20), randomGenerator, n);
    Show show = new Show();
    Tensor points = Tensors.vector(i -> Tensors.of(RealScalar.of(i), tensor.Get(i)), n);
    Clip domain = Clips.positive(n - 1);
    {
      Interpolation interpolation = LanczosInterpolation.of(tensor);
      Showable showable = show.add(Plot.of(interpolation::At, domain, PlotOption.STRICT));
      showable.setStroke(STROKE);
      showable.setLabel("Lanczos");
    }
    show.setShowLabel("BSplineInterpolation");
    for (int degree = 0; degree <= max_degree; ++degree) {
      Interpolation interpolation = BSplineInterpolation.of(degree, tensor);
      Showable showable = show.add(Plot.of(interpolation::At, domain, PlotOption.STRICT));
      showable.setLabel("degree " + degree);
    }
    {
      Showable showable = show.add(ListPlot.of(points));
      showable.setLabel("points");
    }
    return show;
  }

  static void main() {
    new BSplineInterpDemo().runStandalone();
  }
}
