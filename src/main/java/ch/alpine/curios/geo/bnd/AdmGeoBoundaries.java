// code by jph
package ch.alpine.curios.geo.bnd;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.locationtech.jts.geom.Point;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.ext.HomeDirectory;

public enum AdmGeoBoundaries implements GeoBoundaries {
  ADM0,
  ADM1,
  ADM2;

  private GeoBoundaries geoBoundaries = null;

  public Path path() {
    return HomeDirectory.Database.resolve("GeoBoundaries", //
        "geoBoundariesCGAZ_" + name() + ".geojson");
  }

  private synchronized GeoBoundaries geoBoundaries() {
    if (Objects.isNull(geoBoundaries))
      try {
        geoBoundaries = new JsonGeoBoundaries(path());
      } catch (IOException e) {
        e.printStackTrace();
        geoBoundaries = EmptyGeoBoundaries.INSTANCE;
      }
    return geoBoundaries;
  }

  @Override
  public List<String> features() {
    return geoBoundaries().features();
  }

  @Override
  public Tensor geometries(String name) {
    return geoBoundaries().geometries(name);
  }

  @Override
  public Optional<String> inside(Point point) {
    return geoBoundaries().inside(point);
  }
}
