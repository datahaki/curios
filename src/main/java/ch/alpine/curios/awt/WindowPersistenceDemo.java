// code by chatgpt
package ch.alpine.curios.awt;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.prefs.Preferences;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.CtrlW;

public class WindowPersistenceDemo {
  private static final Preferences prefs = Preferences.userNodeForPackage(WindowPersistenceDemo.class);
  private static final int DEFAULT_X = 100;
  private static final int DEFAULT_Y = 100;
  private static final int DEFAULT_WIDTH = 800;
  private static final int DEFAULT_HEIGHT = 600;

  public static void main(String[] args) {
    SwingUtilities.invokeLater(WindowPersistenceDemo::openWindow);
  }

  private static void openWindow() {
    JFrame jFrame = new JFrame("Window Persistence Demo");
    CtrlW.closes(jFrame);
    jFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    // Restore window size and position
    int x = prefs.getInt("windowX", DEFAULT_X);
    int y = prefs.getInt("windowY", DEFAULT_Y);
    int width = prefs.getInt("windowWidth", DEFAULT_WIDTH);
    int height = prefs.getInt("windowHeight", DEFAULT_HEIGHT);
    jFrame.setBounds(x, y, width, height);
    // Simple content
    JLabel label = new JLabel("Move or resize this window, then close it.", SwingConstants.CENTER);
    label.setFont(new Font("Arial", Font.PLAIN, 18));
    jFrame.add(label, BorderLayout.CENTER);
    // Restore maximized state
    int state = prefs.getInt("windowState", Frame.NORMAL);
    jFrame.setExtendedState(state);
    // Save window geometry when closing
    jFrame.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosed(WindowEvent e) {
        saveWindowState(jFrame);
      }
    });
    jFrame.setVisible(true);
  }

  private static void saveWindowState(JFrame frame) {
    // Save maximized/normal state
    int state = frame.getExtendedState();
    prefs.putInt("windowState", state);
    // Save geometry only when window is normal
    if (state == Frame.NORMAL) {
      Rectangle bounds = frame.getBounds();
      prefs.putInt("windowX", bounds.x);
      prefs.putInt("windowY", bounds.y);
      prefs.putInt("windowWidth", bounds.width);
      prefs.putInt("windowHeight", bounds.height);
    }
    System.out.println("Window state saved!");
    // Force persistence to storage
    try {
      prefs.flush();
      System.out.println("Window state saved!");
    } catch (java.util.prefs.BackingStoreException e) {
      e.printStackTrace();
    }
  }
}
