// code by jph
package ch.alpine.curios.usr;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.prefs.Preferences;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;

public class SplitPane1Demo {
  // Persistent preferences storage
  private static final Preferences prefs = Preferences.userNodeForPackage(SplitPane1Demo.class);
  private static final String DIVIDER_LOCATION = "dividerLocation";
  private static final int DEFAULT_DIVIDER_LOCATION = 250;

  public static void main(String[] args) {
    SwingUtilities.invokeLater(SplitPane1Demo::openFrame);
  }

  private static void openFrame() {
    JFrame frame = new JFrame("JSplitPane Persistence Demo");
    frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    // Left component
    JPanel leftPanel = new JPanel(new BorderLayout());
    leftPanel.add(new JLabel("Left Component", SwingConstants.CENTER), BorderLayout.CENTER);
    leftPanel.setBackground(Color.LIGHT_GRAY);
    // Right component
    JPanel rightPanel = new JPanel(new BorderLayout());
    rightPanel.add(new JLabel("Right Component", SwingConstants.CENTER), BorderLayout.CENTER);
    rightPanel.setBackground(Color.WHITE);
    // Create JSplitPane
    JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
    {
      splitPane.setUI(new BasicSplitPaneUI() {
        @Override
        public BasicSplitPaneDivider createDefaultDivider() {
          return new BasicSplitPaneDivider(this) {
            {
              setBackground(Color.RED);
            }

            @Override
            public void paint(Graphics g) {
              g.setColor(Color.RED);
              g.fillRect(0, 0, getWidth(), getHeight());
            }
          };
        }
      });
    }
    splitPane.setResizeWeight(0.0);
    frame.add(splitPane, BorderLayout.CENTER);
    frame.setSize(800, 500);
    frame.setLocationRelativeTo(null);
    // Restore divider position when opening the frame
    frame.addWindowListener(new WindowAdapter() {
      @Override
      public void windowOpened(WindowEvent e) {
        int location = prefs.getInt(DIVIDER_LOCATION, DEFAULT_DIVIDER_LOCATION);
        splitPane.setDividerLocation(location);
      }

      @Override
      public void windowClosing(WindowEvent e) {
        saveDividerLocation(splitPane);
      }

      @Override
      public void windowClosed(WindowEvent e) {
        saveDividerLocation(splitPane);
      }
    });
    frame.setVisible(true);
  }

  // Save divider position in persistent preferences
  private static void saveDividerLocation(JSplitPane splitPane) {
    int location = splitPane.getDividerLocation();
    prefs.putInt(DIVIDER_LOCATION, location);
    System.out.println("Saved divider location: " + location);
  }
}
