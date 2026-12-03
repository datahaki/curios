// code by jph
package ch.alpine.curios.pdf;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ShowManipulate;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.PDF;
import ch.alpine.tensor.pdf.c.ChiSquareDistribution;
import ch.alpine.tensor.pdf.c.GammaDistribution;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class ChiSquaredDistributionDemo extends ShowManipulate {
  public Scalar alpha = RealScalar.of(2.3);
  public Clip clip = Clips.positive(10);

  @Override
  public Show getShow() {
    Distribution d1 = GammaDistribution.of(alpha.multiply(Rational.HALF), RealScalar.TWO);
    Distribution d2 = ChiSquareDistribution.of(alpha);
    Show show = new Show();
    show.add(Plot.of(PDF.of(d1)::at, clip)).setLabel("gamma");
    show.add(Plot.of(PDF.of(d2)::at, clip)).setLabel("chisquared");
    return show;
  }

  static void main() {
    new ChiSquaredDistributionDemo().runStandalone();
  }
}
