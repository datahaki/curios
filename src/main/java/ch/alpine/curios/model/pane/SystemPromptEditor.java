// code by gemini
package ch.alpine.curios.model.pane;

import java.awt.KeyboardFocusManager;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.JTextArea;

public class SystemPromptEditor {
  private final JTextArea jTextArea = new JTextArea();

  public SystemPromptEditor(String initialPrompt, Runnable onRestartRequested) {
    if (initialPrompt != null)
      jTextArea.setText(initialPrompt);
    jTextArea.setLineWrap(true);
    jTextArea.setWrapStyleWord(true);
    jTextArea.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
    jTextArea.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
    jTextArea.addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent keyEvent) {
        if (keyEvent.getKeyCode() == KeyEvent.VK_ENTER && keyEvent.getModifiersEx() == 0) {
          keyEvent.consume();
          onRestartRequested.run();
        }
      }
    });
  }

  public JTextArea jTextArea() {
    return jTextArea;
  }

  public String text() {
    return jTextArea.getText();
  }
}
