// code by jph
package ch.alpine.curios.biv;

import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.noise.NativeContinuousNoise;
import ch.alpine.sophis.noise.PerlinContinuousNoise;
import ch.alpine.sophis.noise.SimplexContinuousNoise;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.num.Boole;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class R2NoisePlot extends DensityPlotProvider {
  @ReflectionMarker
  enum NoiseType {
    PERLIN(PerlinContinuousNoise.FUNCTION),
    SIMPLEX(SimplexContinuousNoise.FUNCTION);

    final NativeContinuousNoise func;

    private NoiseType(NativeContinuousNoise noise) {
      this.func = noise;
    }
  }

  public NoiseType noiseType = NoiseType.PERLIN;
  public Clip clipX = Clips.absolute(5);
  public Clip clipY = Clips.absolute(5);
  @FieldClip(min = "-1", max = "1")
  @FieldSlider(showValue = true)
  public Scalar thresh = RealScalar.ZERO;

  @Override
  public Scalar apply(Scalar x, Scalar y) {
    return Boole.of(Scalars.lessThan(thresh, noiseType.func.apply(Unprotect.byRef(x, y))));
  }

  @Override
  public CoordinateBoundingBox cbb() {
    return CoordinateBoundingBox.of(clipX, clipY);
  }

  static void main() {
    new R2NoisePlot().runStandalone();
  }
}
