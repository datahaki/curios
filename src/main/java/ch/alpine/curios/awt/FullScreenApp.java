// code by jph
package ch.alpine.curios.awt;

import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import ch.alpine.bridge.pro.WindowProvider;

class FullScreenApp implements WindowProvider {
  private final JFrame jFrame = new JFrame("Full Screen Window");

  @Override
  public Window getWindow() {
    GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
    jFrame.setUndecorated(true); // <- does not matter
    jFrame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    JButton closeButton = new JButton("Exit (Esc)");
    closeButton.addActionListener(_ -> closeWindow(device));
    JPanel panel = new JPanel(new BorderLayout());
    panel.add(closeButton, BorderLayout.SOUTH);
    jFrame.setContentPane(panel);
    JComponent root = jFrame.getRootPane();
    root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "exitApp");
    root.getActionMap().put("exitApp", new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        closeWindow(device);
      }
    });
    if (device.isFullScreenSupported())
      device.setFullScreenWindow(jFrame);
    else
      jFrame.setExtendedState(Frame.MAXIMIZED_BOTH);
    return jFrame;
  }

  private void closeWindow(GraphicsDevice device) {
    if (device.getFullScreenWindow() == jFrame)
      device.setFullScreenWindow(null);
    jFrame.dispose();
  }

  static void main() {
    new FullScreenApp().runStandalone();
  }
}
