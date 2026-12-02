// code by jph
package ch.alpine.curios.geo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Throw;
import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.io.Import;
import ch.alpine.tensor.io.StringScalarQ;

enum StaticHelper {
  ;
  private static final Path path = HomeDirectory.Documents.resolve("2024_routes.csv");

  public static List<RouteRecord> segments() {
    if (Files.exists(path))
      try {
        Tensor tensor = Import.of(path);
        Throw.unless(!StringScalarQ.any(tensor));
        return tensor.stream().map(RouteRecord::of).collect(Collectors.toList());
      } catch (Exception e) {
        e.printStackTrace();
      }
    return new ArrayList<>();
  }
}
