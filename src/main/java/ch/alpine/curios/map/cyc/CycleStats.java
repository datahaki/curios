package ch.alpine.curios.map.cyc;

import java.awt.Container;
import java.util.List;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowComponent;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.pdf.BinningMethods;
import ch.alpine.tensor.pdf.PDF;
import ch.alpine.tensor.pdf.UnivariateDistribution;
import ch.alpine.tensor.pdf.c.HistogramDistribution;

@ReflectionMarker
class CycleStats implements ManipulateProvider {
  public Boolean groupByDate = false;

  enum PlotType {
    Distributions,
    ScatterPlot,
  }

  enum DataType {
    DIST,
    UPDN;
  }

  public PlotType plotType = PlotType.Distributions;
  public DataType dataType = DataType.DIST;
  // ---
  private final ShowComponent showComponent = new ShowComponent();

  @Override
  public Container getContainer() {
    Show show = new Show();
    List<RouteRecord> list = groupByDate //
        ? RouteDatabase.INSTANCE.groupByDate()
        : RouteDatabase.INSTANCE.routeRecords();
    Tensor samples = Tensor.of(list.stream() //
        .map(DataType.DIST.equals(dataType) ? r -> r.dist() : r -> r.updn()));
    switch (plotType) {
    case Distributions: {
      for (BinningMethods binningMethods : BinningMethods.values()) {
        UnivariateDistribution distribution = //
            (UnivariateDistribution) HistogramDistribution.of(samples, binningMethods);
        show.add(Plot.of(PDF.of(distribution)::at, distribution.support()));
      }
      show.setShowLabel("" + list.size());
      break;
    }
    case ScatterPlot: {
      Tensor points = Tensor.of(list.stream().map(r -> Tensors.of(r.dist(), r.updn())));
      show.add(ListPlot.of(points));
      break;
    }
    }
    showComponent.setShow(show);
    return showComponent;
  }

  static void main() {
    new CycleStats().runStandalone();
  }
}
