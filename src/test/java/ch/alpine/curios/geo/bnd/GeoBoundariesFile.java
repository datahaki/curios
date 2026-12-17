// code by gemini
package ch.alpine.curios.geo.bnd;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;

import com.bedatadriven.jackson.datatype.jts.JtsModule;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.Throw;
import ch.alpine.tensor.ext.Cache;
import ch.alpine.tensor.ext.HomeDirectory;

/** this implementation is too slow */
enum GeoBoundariesFile {
  ADM0,
  ADM1,
  ADM2;

  @JsonIgnoreProperties(ignoreUnknown = true)
  private record PropertiesStub(Map<String, Object> properties) {
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  private record FeatureStub(Map<String, Object> properties, JsonNode geometry) {
  }

  private static class MapperHolder {
    static final ObjectMapper INSTANCE = createMapper();
  }

  private static ObjectMapper objectMapper() {
    return MapperHolder.INSTANCE;
  }

  private static ObjectMapper createMapper() {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JtsModule());
    return mapper;
  }

  private final Set<String> names = new TreeSet<>();
  private List<String> sortedNames;
  private boolean namesLoaded;
  private final Cache<String, Tensor> cache = Cache.of(this::compute, 10);

  public File file() {
    return HomeDirectory.Database.resolve("GeoBoundaries", //
        "geoBoundariesCGAZ_" + name() + ".geojson").toFile();
  }

  private synchronized void ensureNamesLoaded() {
    if (!namesLoaded) {
      try (JsonParser parser = objectMapper().getFactory().createParser(file())) {
        while (parser.nextToken() != null)
          if (parser.currentToken() == JsonToken.FIELD_NAME && "features".equals(parser.currentName()))
            if (parser.nextToken() == JsonToken.START_ARRAY)
              while (parser.nextToken() == JsonToken.START_OBJECT)
                names.add(readShapeName(objectMapper().readValue(parser, PropertiesStub.class)));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
      sortedNames = Collections.unmodifiableList(new ArrayList<>(names));
      namesLoaded = true;
    }
  }

  private static String readShapeName(PropertiesStub stub) {
    if (stub.properties() != null) {
      Object value = stub.properties().get("shapeName");
      if (value != null)
        return value.toString();
    }
    return "Unknown";
  }

  public List<String> countries() {
    ensureNamesLoaded();
    return sortedNames;
  }

  public Optional<String> inside(Point point) {
    return findFeature(feature -> containsPoint(feature, point)) //
        .map(this::shapeName);
  }

  private Geometry getCountry(String target) {
    return findFeature(feature -> target.equals(shapeName(feature))) //
        .map(feature -> toGeometry(feature.geometry())) //
        .orElse(null);
  }

  public Tensor cache_apply(String name) {
    ensureNamesLoaded();
    return names.contains(name) //
        ? cache.apply(name)
        : null;
  }

  private Tensor compute(String name) {
    Throw.unless(names.contains(name));
    Geometry geometry = getCountry(name);
    if (Objects.isNull(geometry))
      return null;
    try {
      Tensor paths = Tensors.reserve(geometry.getNumGeometries());
      for (int i = 0; i < geometry.getNumGeometries(); i++) {
        Geometry polygon = geometry.getGeometryN(i);
        Coordinate[] coordinates = polygon.getCoordinates();
        final int last = coordinates.length - 1;
        final boolean equals2d = coordinates[0].equals2D(coordinates[last], 1e-12);
        final int limit = equals2d ? last : coordinates.length;
        if (3 < limit) {
          Tensor path = Tensor.of(Stream.of(coordinates) //
              .limit(limit) //
              .map(GeoBoundariesFile::toPoint), limit);
          paths.append(path);
        }
      }
      return paths;
    } catch (Exception e) {
      return null;
    }
  }

  private Optional<FeatureStub> findFeature(Predicate<FeatureStub> predicate) {
    try (JsonParser parser = objectMapper().getFactory().createParser(file())) {
      while (parser.nextToken() != null)
        if (parser.currentToken() == JsonToken.FIELD_NAME && "features".equals(parser.currentName()))
          if (parser.nextToken() == JsonToken.START_ARRAY)
            while (parser.nextToken() == JsonToken.START_OBJECT) {
              FeatureStub feature = objectMapper().readValue(parser, FeatureStub.class);
              if (predicate.test(feature))
                return Optional.of(feature);
            }
    } catch (Exception exception) {
      exception.printStackTrace();
    }
    return Optional.empty();
  }

  private String shapeName(FeatureStub feature) {
    if (feature.properties() != null) {
      Object value = feature.properties().get("shapeName");
      if (value != null)
        return value.toString();
    }
    return "Unknown";
  }

  private static boolean containsPoint(FeatureStub feature, Point point) {
    Geometry geometry = toGeometry(feature.geometry());
    return geometry != null //
        && geometry.getEnvelopeInternal().contains(point.getCoordinate()) //
        && geometry.contains(point);
  }

  private static Geometry toGeometry(JsonNode geometryNode) {
    if (geometryNode == null || geometryNode.isNull())
      return null;
    try {
      return objectMapper().treeToValue(geometryNode, Geometry.class);
    } catch (Exception exception) {
      return null;
    }
  }

  /** @param coordinate
   * - @return interprets the input coordinate as if with unit "deg" and maps to rad */
  private static Tensor toPoint(Coordinate coordinate) {
    return Tensors.of( //
        SI.DEGREES.equipWithUnitNormalize(coordinate.x), //
        SI.DEGREES.equipWithUnitNormalize(coordinate.y));
  }
}
