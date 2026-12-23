// code by jph
package ch.alpine.curios.geo.cyc;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Function;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.BarChart;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.Plot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.pdf.BinningMethods;
import ch.alpine.tensor.pdf.PDF;
import ch.alpine.tensor.pdf.UnivariateDistribution;
import ch.alpine.tensor.pdf.c.HistogramDistribution;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.red.Max;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class CycleStats extends ShowManipulate {
  private static final Scalar MT_EVEREST = Quantity.of(8848.86, "m");
  // ---
  public Boolean groupByDate = false;

  @ReflectionMarker
  enum PlotType {
    Distributions,
    ScatterPlot,
    BarChart,
  }

  @ReflectionMarker
  enum DataType {
    Distance,
    UpDn;
  }

  public PlotType plotType = PlotType.Distributions;
  public DataType dataType = DataType.Distance;

  private Function<RouteRecord, Scalar> extract() {
    return DataType.Distance.equals(dataType) ? r -> r.dist() : r -> r.updn();
  }

  @Override
  protected Show getShow() {
    Show show = new Show();
    List<RouteRecord> list = groupByDate //
        ? RouteDatabase.INSTANCE.groupByDate()
        : RouteDatabase.INSTANCE.routeRecords();
    // ---
    Tensor samples = Tensor.of(list.stream().map(extract()));
    switch (plotType) {
    case Distributions: {
      Scalar max = (Scalar) Max.of(samples);
      Clip clip = Clips.positive(max);
      EnumMap<BinningMethods, UnivariateDistribution> map = new EnumMap<>(BinningMethods.class);
      for (BinningMethods binningMethods : BinningMethods.values()) {
        UnivariateDistribution univariateDistribution = (UnivariateDistribution) HistogramDistribution.of(samples, binningMethods);
        map.put(binningMethods, univariateDistribution);
        clip = Clips.cover(clip, univariateDistribution.support());
      }
      for (BinningMethods binningMethods : BinningMethods.values()) {
        UnivariateDistribution univariateDistribution = map.get(binningMethods);
        show.add(Plot.of(PDF.of(univariateDistribution)::at, clip)).setLabel(binningMethods.name());
      }
      show.setShowLabel("" + list.size());
      break;
    }
    case ScatterPlot: {
      for (Splits splits : Splits.values()) {
        Tensor points = Tensor.of(list.stream() //
            .filter(splits::isInside) //
            .map(r -> Tensors.of(r.dist(), r.updn())));
        Showable showable = show.add(ListPlot.of(points));
        showable.setLabel(splits.legend);
      }
      break;
    }
    case BarChart: {
      Tensor points = Tensors.empty();
      for (Splits splits : Splits.values())
        points.append(list.stream() //
            .filter(splits::isInside) //
            .map(extract()) //
            .reduce(Scalar::add) //
            .orElseThrow());
      if (DataType.UpDn.equals(dataType))
        points = points.divide(MT_EVEREST);
      Showable showable = show.add(BarChart.of(Tensors.of(points)));
      if (DataType.UpDn.equals(dataType))
        showable.setLabel("# Mt Everest");
      break;
    }
    default:
      break;
    }
    return show;
  }

  static void main() {
    new CycleStats().runStandalone();
  }
}
