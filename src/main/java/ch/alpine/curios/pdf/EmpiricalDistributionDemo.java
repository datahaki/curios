// code by jph
package ch.alpine.curios.pdf;

import java.awt.Container;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.pdf.CDF;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.InverseCDF;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.EmpiricalDistribution;
import ch.alpine.tensor.pdf.c.HistogramDistribution;
import ch.alpine.tensor.red.Mean;
import ch.alpine.tensor.red.Variance;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class EmpiricalDistributionDemo implements ManipulateProvider {
  public Integer seed = 0;
  @FieldSelectionCallback("hasInverseCDF")
  public PdfEx pdfEx = PdfEx.NORMAL;
  public Integer samples = 1000;

  @ReflectionMarker
  public List<PdfEx> hasInverseCDF() {
    return Stream.of(PdfEx.values()) //
        .filter(pdfEx -> pdfEx.distribution instanceof InverseCDF) //
        .toList();
  }

  @Override
  public Container getContainer() {
    Distribution masterdis = pdfEx.distribution;
    Random random = new Random(seed);
    Tensor vector = RandomVariate.of(masterdis, random, samples);
    Show show0 = new Show("CDF");
    Show show1 = new Show("InverseCDF");
    {
      CDF cdf = CDF.of(masterdis);
      show0.add(Plot.of(cdf::p_lessThan, pdfEx.clipX)).setLabel("mean=" + Mean.of(masterdis));
      InverseCDF inverseCDF = InverseCDF.of(masterdis);
      show1.add(Plot.of(inverseCDF::quantile, Clips.interval(0.01, 0.99), PlotOption.STRICT)) //
          .setLabel("var=" + Variance.of(masterdis));
    }
    EmpiricalDistribution empirical = (EmpiricalDistribution) EmpiricalDistribution.of(vector);
    {
      CDF cdf = CDF.of(empirical);
      show0.add(Plot.of(cdf::p_lessThan, empirical.support())).setLabel("mean=" + Mean.of(empirical));
      InverseCDF inverseCDF = InverseCDF.of(empirical);
      show1.add(Plot.of(inverseCDF::quantile, Clips.unit(), PlotOption.STRICT)) //
          .setLabel("var=" + Variance.of(empirical));
    }
    {
      Distribution histogram = HistogramDistribution.of(vector);
      CDF cdf = CDF.of(histogram);
      show0.add(Plot.of(cdf::p_lessThan, empirical.support())).setLabel("mean=" + Mean.of(histogram));
      InverseCDF inverseCDF = InverseCDF.of(histogram);
      show1.add(Plot.of(inverseCDF::quantile, Clips.unit(), PlotOption.STRICT)) //
          .setLabel("var=" + Variance.of(histogram));
    }
    return ShowGridComponent.of(show0, show1);
  }

  static void main() {
    new EmpiricalDistributionDemo().runStandalone();
  }
}
