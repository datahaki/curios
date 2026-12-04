// code by jph
package ch.alpine.curios.geo;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import ch.alpine.bridge.geo.Sunpoint;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class Twilight {
  public Boolean display = true;
  public Boolean now = true;
  public LocalDateTime utc = LocalDateTime.now(ZoneOffset.UTC).withNano(0);

  public Sunpoint sunpoint() {
    return now //
        ? Sunpoint.now()
        : Sunpoint.of(utc);
  }
}
