// code by jph
package ch.alpine.curios.map.cyc;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Throw;
import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.io.Import;
import ch.alpine.tensor.io.StringScalarQ;

enum RouteDatabase {
  ;
  private static final Path PATH = HomeDirectory.Documents.resolve("2024_routes.csv");

  public static List<RouteRecord> segments() {
    if (Files.exists(PATH))
      try {
        Tensor tensor = Import.of(PATH);
        Throw.unless(!StringScalarQ.any(tensor));
        return tensor.stream().map(RouteRecord::of).collect(Collectors.toList());
      } catch (Exception e) {
        e.printStackTrace();
      }
    return new ArrayList<>();
  }

  public static RouteRecord append(RouteParam routeParam, Tensor pathSeq) {
    String line = routeParam.line(pathSeq);
    IO.println(line);
    try {
      Files.writeString(PATH, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return routeParam.rec(pathSeq);
  }
}
