// code by jph
package ch.alpine.curios.dict;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.text.BadLocationException;
import javax.swing.text.StyledDocument;

import ch.alpine.bridge.dict.Dict;
import ch.alpine.bridge.dict.DictCollection;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.extern.HomeDirectory;

@ReflectionMarker
class XwordQuery implements ManipulateProvider {
  @FieldSelectionCallback("names")
  public String section = "eng-";

  public List<String> names() {
    return dictCollection.filters();
  }

  public String regex = "";
  public Font font = new Font(Font.DIALOG, Font.PLAIN, 14);
  @FieldClip(min = "1", max = "5")
  @FieldSlider(showValue = true)
  public transient Fuse find = Fuse.init();
  // ---
  private final JScrollPane jScrollPane;
  private final JTextPane jTextPane = new JTextPane();
  private final StyledDocument styledDocument = jTextPane.getStyledDocument();
  private final DictCollection dictCollection;

  public XwordQuery(DictCollection dictCollection) {
    this.dictCollection = dictCollection;
    jTextPane.setEditable(false);
    jTextPane.setPreferredSize(new Dimension(400, 400));
    jScrollPane = new JScrollPane(jTextPane, //
        ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, //
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
  }

  @Override
  public Container getContainer() {
    jTextPane.setFont(font);
    try {
      styledDocument.remove(0, styledDocument.getLength());
    } catch (BadLocationException e) {
      e.printStackTrace();
    }
    try {
      styledDocument.insertString(styledDocument.getLength(), regex + "\n", null);
    } catch (BadLocationException e) {
      e.printStackTrace();
    }
    try {
      Pattern _pattern = Pattern.compile(regex);
      Set<String> set = new TreeSet<>();
      for (Dict dict : dictCollection.filter(section).toList()) {
        for (String entry : dict.keySet()) {
          if (_pattern.matcher(entry).matches())
            set.add(entry);
          // ++total;
        }
      }
      try {
        styledDocument.insertString(styledDocument.getLength(), //
            set.stream().collect(Collectors.joining("\n")), null);
      } catch (BadLocationException e) {
        e.printStackTrace();
      }
    } catch (Exception e) {
      System.err.println("not a pattern" + regex);
    }
    jTextPane.setCaretPosition(0);
    JViewport jViewport = jScrollPane.getViewport();
    jViewport.setViewPosition(new Point(0, 0));
    jViewport.revalidate();
    return jScrollPane;
  }

  static void main() {
    FieldsEditorParam.GLOBAL.textFieldFont_override = true;
    FieldsEditorParam.GLOBAL.textFieldFont = new Font(Font.MONOSPACED, Font.BOLD, 16);
    // ---
    Path root = HomeDirectory.Database.resolve("freedict");
    new XwordQuery(DictCollection.of(root)).runStandalone();
  }
}
