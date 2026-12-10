// code by jph
package ch.alpine.curios.pdf;

import java.awt.Container;
import java.util.Random;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Range;
import ch.alpine.tensor.alg.Sort;
import ch.alpine.tensor.pdf.BinningMethods;
import ch.alpine.tensor.pdf.CDF;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.EmpiricalDistribution;
import ch.alpine.tensor.pdf.c.HistogramDistribution;
import ch.alpine.tensor.sca.Clip;

@ReflectionMarker
class HistogramEqualizationDemo implements ManipulateProvider {
  public Integer seed = 0;
  public PdfEx pdfEx = PdfEx.NORMAL;
  public Integer p3 = 100;

  @Override
  public Container getContainer() {
    Random random = new Random(seed);
    Distribution d1 = pdfEx.distribution;
    Tensor vector = Sort.of(RandomVariate.of(d1, random, p3));
    EmpiricalDistribution distribution = (EmpiricalDistribution) EmpiricalDistribution.of(vector);
    Clip support = distribution.support();
    Show show0 = new Show();
    Show show1 = new Show();
    Tensor domain = Range.of(0, p3);
    for (BinningMethods bm : BinningMethods.values()) {
      Distribution histogram = HistogramDistribution.of(vector, bm);
      CDF cdf = CDF.of(histogram);
      Tensor resamp = vector.maps(cdf::p_lessThan);
      show0.add(ListLinePlot.of(vector, resamp)).setLabel("" + bm);
      show1.add(ListLinePlot.of(domain, resamp)).setLabel("" + bm);
    }
    {
      CDF cdf = CDF.of(distribution);
      show0.add(Plot.of(cdf::p_lessThan, support));
      show1.add(ListLinePlot.of(domain, vector.maps(cdf::p_lessThan)));
    }
    return ShowGridComponent.of(show0, show1);
  }

  static void main() {
    new HistogramEqualizationDemo().runStandalone();
  }
}
