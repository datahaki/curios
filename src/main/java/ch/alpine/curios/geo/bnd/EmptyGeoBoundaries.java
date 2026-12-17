// code by jph
package ch.alpine.curios.geo.bnd;

import java.util.List;
import java.util.Optional;

import org.locationtech.jts.geom.Point;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;

enum EmptyGeoBoundaries implements GeoBoundaries {
  INSTANCE;

  @Override
  public List<String> features() {
    return List.of();
  }

  @Override
  public Tensor geometries(String name) {
    return Tensors.empty();
  }

  @Override
  public Optional<String> inside(Point point) {
    return Optional.empty();
  }
}
