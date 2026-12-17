// code by jph
package ch.alpine.curios.geo.cyc;

import java.time.Month;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Throw;
import ch.alpine.tensor.qty.DateTime;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

enum Splits {
  _2023,
  _2024,
  _2026,
  //
  ;

  public final String legend = name().substring(1);
  public final Clip clip;

  Splits() {
    int year = Integer.parseInt(legend);
    Scalar beg = DateTime.of(year + 0, Month.JULY, 1, 0, 0);
    Scalar end = DateTime.of(year + 1, Month.JULY, 1, 0, 0);
    clip = Clips.interval(beg, end);
  }

  public static Splits id(Scalar localDate) {
    DateTime dateTime = (DateTime) localDate;
    for (Splits splits : values()) {
      if (splits.clip.isInside(dateTime))
        return splits;
    }
    throw new Throw(localDate);
  }

  public boolean isInside(RouteRecord routeRecord) {
    return clip.isInside(routeRecord.localDate());
  }
}
