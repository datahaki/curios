// code by jph
package ch.alpine.curios.usr;

import java.awt.Container;
import java.awt.Font;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;

import javax.swing.JTextArea;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.io.Pretty;
import ch.alpine.tensor.qty.DateTime;

@ReflectionMarker
class TableCalendarDemo implements ManipulateProvider {
  public LocalDate beg = LocalDate.of(2026, Month.MAY, 10);
  public LocalDate end = LocalDate.of(2026, Month.OCTOBER, 4);
  private final JTextArea jTextArea = new JTextArea();

  public TableCalendarDemo() {
    jTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
  }

  @Override
  public Container getContainer() {
    System.out.println("from");
    System.out.println(beg);
    System.out.println("until");
    System.out.println(end);
    System.out.println("Su Mo Tu We Th Fr Sa");
    Tensor table = Tensors.empty();
    {
      Tensor row = Tensors.empty();
      LocalDate loc = beg;
      while (loc.isBefore(end)) {
        row.append(DateTime.of(loc, LocalTime.MIDNIGHT));
        DayOfWeek dayOfWeek = loc.getDayOfWeek();
        if (dayOfWeek.equals(DayOfWeek.SATURDAY)) {
          table.append(row);
          row = Tensors.empty();
        }
        loc = loc.plusDays(1);
      }
      if (row.length() != 0)
        table.append(row);
    }
    Tensor days = table.maps(s -> RealScalar.of(((DateTime) s).dayOfMonth()));
    // Export.of(HomeDirectory.Ephemeral.resolve("cal.csv"), table);
    // Export.of(HomeDirectory.Ephemeral.resolve("days.csv"), days);
    jTextArea.setText(Pretty.of(days));
    return jTextArea;
  }

  static void main() {
    new TableCalendarDemo().runStandalone();
  }
}
