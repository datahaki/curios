// code by jph
package ch.alpine.curios.man;

import java.awt.Container;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.swing.LookAndFeels;
import ch.alpine.bridge.util.Fuse;

@ReflectionMarker
class LookAndFeelsDemo implements ManipulateProvider {
  public LookAndFeels lafs = LookAndFeels.LIGHT;
  public transient Fuse fuse = Fuse.init();
  public LocalDate localDate = LocalDate.now();
  JTabbedPane jTabbedPane = new JTabbedPane();

  public LookAndFeelsDemo() {
    jTabbedPane.addTab("button", new JButton("button"));
    jTabbedPane.addTab("text", new JTextArea("text"));
  }

  @Override
  public Container getContainer() {
    if (fuse.getAndClear()) {
      lafs.updateComponentTreeUI();
    }
    return jTabbedPane;
  }

  static void main() {
    new LookAndFeelsDemo().runStandalone();
  }
}
