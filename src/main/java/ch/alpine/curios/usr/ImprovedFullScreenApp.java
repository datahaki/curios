// code by jph
package ch.alpine.curios.usr;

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

class ImprovedFullScreenApp implements WindowProvider {
  private static void closeWindow(JFrame frame, GraphicsDevice device) {
    if (device.getFullScreenWindow() == frame) {
      device.setFullScreenWindow(null);
    }
    frame.dispose();
  }

  @Override
  public Window getWindow() {
    GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
    JFrame frame = new JFrame("Full Screen Window");
    frame.setUndecorated(true);
    frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    JButton closeButton = new JButton("Exit (Esc)");
    closeButton.addActionListener(_ -> closeWindow(frame, device));
    JPanel panel = new JPanel(new BorderLayout());
    panel.add(closeButton, BorderLayout.SOUTH);
    frame.setContentPane(panel);
    JComponent root = frame.getRootPane();
    root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "exitApp");
    root.getActionMap().put("exitApp", new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        closeWindow(frame, device);
      }
    });
    if (device.isFullScreenSupported()) {
      device.setFullScreenWindow(frame);
    } else {
      frame.setExtendedState(Frame.MAXIMIZED_BOTH);
      frame.setVisible(true);
    }
    return frame;
  }

  static void main() {
    new ImprovedFullScreenApp().runStandalone();
  }
}
