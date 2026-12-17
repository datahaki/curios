// code by jph
package ch.alpine.curios.geo.bnd;

import java.util.List;
import java.util.Optional;

import org.locationtech.jts.geom.Point;

import ch.alpine.tensor.Tensor;

public interface GeoBoundaries {
  List<String> features();

  Tensor geometries(String name);

  Optional<String> inside(Point point);
}
