// code by jph
package ch.alpine.curios.fig;

import java.awt.Color;

import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.BarChart;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Range;
import ch.alpine.tensor.alg.Reverse;

@ReflectionMarker
class BarChart2Demo extends ShowManipulate {
  @FieldClip(min = "0", max = "30")
  public Integer numClas = 3;
  @FieldClip(min = "1", max = "30")
  public Integer numData = 8;
  @FieldClip(min = "-5", max = "5")
  public Integer ofs = 0;
  public Boolean stacked = false;
  public Color color = Color.BLUE;

  private Tensor vec() {
    return Range.of(ofs, ofs+numData);
  }
  
  @Override
  protected Show getShow() {
    Tensor series = Tensors.vector(i -> i % 2 == 0 //
        ? vec()
        : Reverse.of(vec() ), numClas);
    Show show = new Show();
    Showable showable = show.add(BarChart.of(series, stacked ? PlotOption.STACKED : PlotOption.CLOSE));
    showable.setColor(color);
    return show;
  }

  static void main() {
    new BarChart2Demo().runStandalone();
  }
}
