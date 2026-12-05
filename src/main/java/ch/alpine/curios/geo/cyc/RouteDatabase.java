// code by jph
package ch.alpine.curios.geo.cyc;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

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

  // class Accumulator {
  // RouteRecord current;
  // }
  public List<RouteRecord> groupByDate() {
    //
    // return routeRecords().stream()
    // .<RouteRecord>gather(Gatherer.<RouteRecord, Accumulator>ofSequential(
    // Accumulator::new,
    // (state, record, downstream) -> {
    // if (state.current == null) {
    // state.current = record;
    // } else if (state.current.localDate().equals(record.localDate())) {
    // state.current = state.current.add(record);
    // } else {
    // if (!downstream.push(state.current)) {
    // return false;
    // }
    // state.current = record;
    // }
    // return true;
    // },
    // (state, downstream) -> {
    // if (state.current != null) {
    // downstream.push(state.current);
    // }
    // }
    // ))
    // .toList();
    // return routeRecords().stream()
    // .gather(Gatherer.ofSequential(
    // Accumulator::new,
    //
    // (state, record, downstream) -> {
    // if (state.current == null) {
    // state.current = record;
    // } else if (state.current.localDate().equals(record.localDate())) {
    // state.current = state.current.add(record);
    // } else {
    // if (!downstream.push(state.current)) {
    // return false;
    // }
    // state.current = record;
    // }
    //
    // return true;
    // },
    //
    // (state, downstream) -> {
    // if (state.current != null) {
    // downstream.push(state.current);
    // }
    // }
    // ))
    // .toList();
    List<RouteRecord> result = new ArrayList<>();
    for (RouteRecord record : routeRecords()) {
      if (!result.isEmpty() && result.getLast().localDate().equals(record.localDate())) {
        int last = result.size() - 1;
        result.set(last, result.get(last).add(record));
      } else {
        result.add(record);
      }
    }
    return result;
    // return new ArrayList<>(routeRecords().stream()//
    // .collect(Collectors.toMap( //
    // RouteRecord::localDate, //
    // Function.identity(), //
    // RouteRecord::add, //
    // LinkedHashMap::new))
    // .values());
    // return routeRecords().stream() //
    // .collect(Collectors.groupingBy( //
    // RouteRecord::localDate, //
    // TreeMap::new, //
    // Collectors.collectingAndThen(Collectors.reducing(RouteRecord::add), Optional::orElseThrow))) //
    // .values() //
    // .stream() //
    // .toList();
  }
}
