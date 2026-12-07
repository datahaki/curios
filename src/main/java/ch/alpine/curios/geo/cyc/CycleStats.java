// code by jph
package ch.alpine.curios.geo.cyc;

import java.util.List;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.pdf.BinningMethods;
import ch.alpine.tensor.pdf.PDF;
import ch.alpine.tensor.pdf.UnivariateDistribution;
import ch.alpine.tensor.pdf.c.HistogramDistribution;

@ReflectionMarker
class CycleStats extends ShowManipulate {
  public Boolean groupByDate = false;

  @ReflectionMarker
  enum PlotType {
    Distributions,
    ScatterPlot,
  }

  @ReflectionMarker
  enum DataType {
    Distance,
    UpDn;
  }

  public PlotType plotType = PlotType.Distributions;
  public DataType dataType = DataType.Distance;

  @Override
  protected Show getShow() {
    Show show = new Show();
    List<RouteRecord> list = groupByDate //
        ? RouteDatabase.INSTANCE.groupByDate()
        : RouteDatabase.INSTANCE.routeRecords();
    // ---
    Tensor samples = Tensor.of(list.stream() //
        .map(DataType.Distance.equals(dataType) ? r -> r.dist() : r -> r.updn()));
    switch (plotType) {
    case Distributions: {
      for (BinningMethods binningMethods : BinningMethods.values()) {
        UnivariateDistribution distribution = //
            (UnivariateDistribution) HistogramDistribution.of(samples, binningMethods);
        show.add(Plot.of(PDF.of(distribution)::at, distribution.support())).setLabel(binningMethods.name());
      }
      show.setShowLabel("" + list.size());
      break;
    }
    case ScatterPlot: {
      for (Splits splits : Splits.values()) {
        Tensor points = Tensor.of(list.stream() //
            .filter(splits::isInside) //
            .map(r -> Tensors.of(r.dist(), r.updn())));
        {
          Showable showable = show.add(ListPlot.of(points));
          showable.setLabel(splits.legend);
        }
        // {
        // Tensor tensor = ConvexHull2D.of(points);
        // show.add(PolygonPlot.of(tensor));
        // }
      }
      break;
    }
    }
    return show;
  }

  static void main() {
    new CycleStats().runStandalone();
  }
}
