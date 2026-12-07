// code by jph
package ch.alpine.curios.fig;

import java.awt.Color;
import java.util.Random;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.BarChart;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.NormalDistribution;
import ch.alpine.tensor.qty.Quantity;

@ReflectionMarker
class BarChartDemo extends ShowManipulate {
  public Integer seed = 0;
  @FieldClip(min = "0", max = "30")
  public Integer numClas = 3;
  @FieldClip(min = "1", max = "30")
  public Integer numData = 8;
  public Boolean stacked = false;
  public Color color = Color.BLUE;

  @Override
  protected Show getShow() {
    Scalar sigma = Quantity.of(1.3, "m");
    Tensor series = RandomVariate.of( //
        NormalDistribution.of(sigma.zero(), sigma), new Random(seed), numClas, numData);
    Show show = new Show();
    Showable showable = show.add(BarChart.of(series, stacked ? PlotOption.STACKED : PlotOption.CLOSE));
    showable.setColor(color);
    return show;
  }

  static void main() {
    new BarChartDemo().runStandalone();
  }
}
