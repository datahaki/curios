// code by jph
package ch.alpine.curios.geo.reg;

import java.util.List;
import java.util.Optional;

import org.locationtech.jts.geom.Point;

import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.curios.geo.bnd.AdmGeoBoundaries;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.sca.exp.Exp;

@ReflectionMarker
class BoundariesParam {
  public AdmGeoBoundaries adm = AdmGeoBoundaries.ADM0;
  @FieldSelectionCallback("countries")
  public String name = "Spain";
  @FieldSlider
  @FieldClip(min = "-20", max = "-2")
  public Integer epsilon = -4;

  @ReflectionMarker
  public List<String> countries() {
    return adm.features();
  }

  public Scalar epsilon() {
    if (epsilon == -20)
      return RealScalar.ZERO;
    return Exp.FUNCTION.apply(RealScalar.of(epsilon));
  }

  // TODO function name is misleading
  public Tensor cache_apply() {
    return adm.geometries(name);
  }

  public void setInside(Point point) {
    Optional<String> optional = adm.inside(point);
    if (optional.isPresent())
      name = optional.orElseThrow();
  }
}
