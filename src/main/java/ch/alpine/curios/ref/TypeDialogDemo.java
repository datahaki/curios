// code by jph
package ch.alpine.curios.ref;

import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javax.swing.JOptionPane;
import javax.swing.JTextArea;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.ext.HomeDirectory;

@ReflectionMarker
class TypeDialogDemo implements ManipulateProvider {
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 12);
  public Integer integer = 123;
  public String string = "text";
  public LocalDate localDate = LocalDate.now();
  public LocalTime localTime = LocalTime.now();
  public LocalDateTime localDateTime = LocalDateTime.now();
  public File file = HomeDirectory.Documents.resolve("some.txt").toFile();
  public Color color = Color.YELLOW;
  public Boolean binary = false;
  public transient Fuse fuse = Fuse.init();
  // ---
  private final JTextArea jTextArea = new JTextArea();

  public TypeDialogDemo() {
    jTextArea.setFont(new Font(Font.DIALOG, Font.PLAIN, 20));
  }

  @Override
  public Container getContainer() {
    jTextArea.setText(ObjectProperties.join(this));
    if (fuse.getAndClear())
      JOptionPane.showMessageDialog(jTextArea, "fuse was pressed");
    return jTextArea;
  }

  static void main() {
    new TypeDialogDemo().runStandalone();
  }
}
