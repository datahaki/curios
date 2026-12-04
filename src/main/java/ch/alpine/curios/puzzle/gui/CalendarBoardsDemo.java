// code by jph
package ch.alpine.curios.puzzle.gui;

import java.time.LocalDate;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.pro.ShowManipulate;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.curios.puzzle.CalendarBoards;

@ReflectionMarker
class CalendarBoardsDemo extends ShowManipulate {
  public CalendarBoards calendarBoards = CalendarBoards.CAESAR;
  public LocalDate localDate = LocalDate.now();

  @Override
  public Show getShow() {
    CalendarDialog calendarDialog = new CalendarDialog(calendarBoards.calendarBoard(), localDate);
    return calendarDialog.getShow();
  }

  static void main() {
    new CalendarBoardsDemo().runStandalone();
  }
}
