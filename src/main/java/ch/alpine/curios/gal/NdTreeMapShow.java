// code by jph
package ch.alpine.curios.gal;

import java.util.List;
import java.util.Random;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.DensityPlot;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.api.ScalarBinaryOperator;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.col.ColorDataIndexed;
import ch.alpine.tensor.col.ColorDataLists;
import ch.alpine.tensor.opt.nd.BoxRandomSample;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.opt.nd.NdCenters;
import ch.alpine.tensor.opt.nd.NdCollectNearest;
import ch.alpine.tensor.opt.nd.NdMap;
import ch.alpine.tensor.opt.nd.NdTreeMap;
import ch.alpine.tensor.pdf.RandomSample;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class NdTreeMapShow extends ShowManipulate {
  private static final CoordinateBoundingBox CBB = CoordinateBoundingBox.of(Clips.unit(), Clips.unit());
  private static final BoxRandomSample boxRandomSample = new BoxRandomSample(CBB);
  public Integer seed = 0;
  @FieldClip(min = "1", max = "1000")
  public Integer limit = 20;
  public Boolean discrete = false;
  public ColorDataGradients cdg = ColorDataGradients.HYPSOMETRIC;
  public ColorDataLists cdl = ColorDataLists._097;
  private NdMap<Scalar> ndMap;

  @Override
  protected Show getShow() {
    ndMap = NdTreeMap.of(CBB);
    int count = -1;
    for (Tensor point : RandomSample.of(boxRandomSample, new Random(seed), limit)) {
      ndMap.insert(point, RealScalar.of(++count));
    }
    Show show = new Show();
    ScalarBinaryOperator sbo;
    ColorDataIndexed cyclic = cdl.cyclic();
    if (discrete) {
      sbo = (x, y) -> //
      NdCollectNearest.of(ndMap, NdCenters.VECTOR_2_NORM.apply(Tensor.wrap(List.of(x, y)))).value();
    } else {
      sbo = (x, y) -> //
      NdCollectNearest.of(ndMap, NdCenters.VECTOR_2_NORM.apply(Tensor.wrap(List.of(x, y)))).distance();
    }
    show.add(DensityPlot.of(sbo, CBB, discrete ? cyclic : cdg));
    return show;
  }

  static void main() {
    new NdTreeMapShow().runStandalone();
  }
}
