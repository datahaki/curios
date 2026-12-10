package ch.alpine.curios.man;

import java.time.LocalDate;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.swing.LookAndFeels;
import ch.alpine.bridge.util.Fuse;

@ReflectionMarker
class LookAndFeelsDemo extends ShowManipulate {
  public LookAndFeels lafs = LookAndFeels.LIGHT;
  public transient Fuse fuse = Fuse.init();
  public LocalDate localDate = LocalDate.now();

  @Override
  protected Show getShow() {
    if (fuse.getAndClear()) {
      lafs.updateComponentTreeUI();
    }
    return new Show();
  }

  static void main() {
    new LookAndFeelsDemo().runStandalone();
  }
}
