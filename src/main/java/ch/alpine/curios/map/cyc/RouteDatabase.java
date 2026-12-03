// code by jph
package ch.alpine.curios.map.cyc;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Throw;
import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.io.Import;
import ch.alpine.tensor.io.StringScalarQ;

enum RouteDatabase {
  INSTANCE;

  private final Path path = HomeDirectory.Documents.resolve("2024_routes.csv");
  private final List<RouteRecord> routeRecords = new LinkedList<>();

  RouteDatabase() {
    if (Files.exists(path))
      try {
        Tensor tensor = Import.of(path);
        Throw.unless(!StringScalarQ.any(tensor));
        tensor.stream() //
            .map(RouteRecord::of) //
            .forEach(routeRecords::add);
      } catch (Exception e) {
        e.printStackTrace();
      }
    else
      System.err.println("database not found");
  }

  public void append(RouteParam routeParam, Tensor pathSeq) {
    String line = routeParam.line(pathSeq);
    IO.println(line);
    try {
      Files.writeString(path, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      routeRecords.add(routeParam.rec(pathSeq));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public List<RouteRecord> routeRecords() {
    return Collections.unmodifiableList(routeRecords);
  }

  public List<RouteRecord> groupByDate() {
    Map<Scalar, List<RouteRecord>> map = routeRecords().stream() //
        .collect(Collectors.groupingBy(r -> r.localDate(), TreeMap::new, Collectors.toList()));
    List<RouteRecord> list = new ArrayList<>();
    for (var entry : map.entrySet()) {
      Scalar dist = entry.getValue().stream().map(RouteRecord::dist).reduce(Scalar::add).orElseThrow();
      Scalar up = entry.getValue().stream().map(RouteRecord::up).reduce(Scalar::add).orElseThrow();
      Scalar dn = entry.getValue().stream().map(RouteRecord::dn).reduce(Scalar::add).orElseThrow();
      RouteRecord routeRecord = new RouteRecord(entry.getKey(), dist, up, dn, null);
      list.add(routeRecord);
    }
    return list;
  }
}
