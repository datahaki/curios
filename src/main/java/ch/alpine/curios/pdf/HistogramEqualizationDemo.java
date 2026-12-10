// code by jph
package ch.alpine.curios.pdf;

import java.util.Random;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Sort;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.pdf.BinningMethods;
import ch.alpine.tensor.pdf.CDF;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.EmpiricalDistribution;
import ch.alpine.tensor.pdf.c.ErlangDistribution;
import ch.alpine.tensor.pdf.c.HistogramDistribution;
import ch.alpine.tensor.sca.Clip;

@ReflectionMarker
class HistogramEqualizationDemo extends ShowManipulate {
  public Integer seed = 0;
  public Scalar p1 = RealScalar.of(1.2);
  public Scalar p2 = RealScalar.of(1.3);
  public Integer p3 = 1000;

  @Override
  protected Show getShow() {
    Random random = new Random(seed);
    Distribution d1 = ErlangDistribution.of(p1.number().intValue(), p2);
    Tensor vector = Sort.of(RandomVariate.of(d1, random, p3));
    EmpiricalDistribution distribution = (EmpiricalDistribution) EmpiricalDistribution.of(vector);
    Clip support = distribution.support();
    Show show = new Show();
    for (BinningMethods bm : BinningMethods.values()) {
      Distribution d2 = HistogramDistribution.of(vector, bm);
      CDF cdf = CDF.of(d2);
      Tensor resamp = vector.maps(cdf::p_lessThan);
      Tensor xdata = Subdivide.intermediate_increasing(support, resamp.length());
      show.add(ListLinePlot.of(xdata, resamp)).setLabel("" + bm);
    }
    {
      CDF cdf = CDF.of(distribution);
      show.add(Plot.of(cdf::p_lessThan, support));
    }
    return show;
  }

  static void main() {
    new HistogramEqualizationDemo().runStandalone();
  }
}
