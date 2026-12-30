// code by gemini
package ch.alpine.curios.model.pane;

import java.awt.KeyboardFocusManager;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.JTextArea;

public class SystemPromptEditor {
  private final JTextArea textArea = new JTextArea();

  public SystemPromptEditor(String initialPrompt, Runnable onRestartRequested) {
    if (initialPrompt != null)
      textArea.setText(initialPrompt);
    textArea.setLineWrap(true);
    textArea.setWrapStyleWord(true);
    textArea.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
    textArea.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
    textArea.addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_ENTER && event.getModifiersEx() == 0) {
          event.consume();
          onRestartRequested.run();
        }
      }
    });
  }

  public JTextArea textArea() {
    return textArea;
  }

  public String text() {
    return textArea.getText();
  }
}
