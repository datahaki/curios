// code by jph
package ch.alpine.curios.usr;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

public class SplitPane3Demo {
  private static final Preferences prefs = Preferences.userNodeForPackage(SplitPane3Demo.class);
  private static final String DIVIDER_LOCATION = "dividerLocation";
  private static final int DEFAULT_DIVIDER_LOCATION = 250;

  public static void main(String[] args) {
    SwingUtilities.invokeLater(SplitPane3Demo::openFrame);
  }

  private static void openFrame() {
    JFrame frame = new JFrame("Custom Interactive JSplitPane");
    frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    // Left panel
    JPanel leftPanel = new JPanel(new BorderLayout());
    leftPanel.setBackground(new Color(240, 240, 240));
    JLabel leftLabel = new JLabel("LEFT COMPONENT", SwingConstants.CENTER);
    leftLabel.setFont(new Font("Arial", Font.BOLD, 18));
    leftPanel.add(leftLabel, BorderLayout.CENTER);
    // Right panel
    JPanel rightPanel = new JPanel(new BorderLayout());
    rightPanel.setBackground(Color.WHITE);
    JLabel rightLabel = new JLabel("RIGHT COMPONENT", SwingConstants.CENTER);
    rightLabel.setFont(new Font("Arial", Font.BOLD, 18));
    rightPanel.add(rightLabel, BorderLayout.CENTER);
    // Create split pane
    JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
    splitPane.setResizeWeight(0.0);
    splitPane.setContinuousLayout(true);
    splitPane.setDividerSize(18);
    // Custom divider UI
    splitPane.setUI(new BasicSplitPaneUI() {
      @Override
      public BasicSplitPaneDivider createDefaultDivider() {
        return new BasicSplitPaneDivider(this) {
          private boolean hovering = false;
          private boolean pressed = false;
          {
            setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
            MouseAdapter mouseHandler = new MouseAdapter() {
              @Override
              public void mouseEntered(MouseEvent e) {
                hovering = true;
                repaint();
              }

              @Override
              public void mouseExited(MouseEvent e) {
                hovering = false;
                repaint();
              }

              @Override
              public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
              }

              @Override
              public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
              }
            };
            addMouseListener(mouseHandler);
          }

          @Override
          public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean vertical = getOrientation() == JSplitPane.HORIZONTAL_SPLIT;
            // Background gradient
            GradientPaint gradient;
            if (vertical) {
              gradient = new GradientPaint(0, 0, new Color(120, 0, 0), w, 0, new Color(220, 20, 40));
            } else {
              gradient = new GradientPaint(0, 0, new Color(120, 0, 0), 0, h, new Color(220, 20, 40));
            }
            g2.setPaint(gradient);
            g2.fillRoundRect(2, 2, w - 4, h - 4, 12, 12);
            // Handle dimensions
            int handleW = vertical ? 10 : 54;
            int handleH = vertical ? 54 : 10;
            int handleX = (w - handleW) / 2;
            int handleY = (h - handleH) / 2;
            // Handle color depends on mouse state
            Color handleColor;
            if (pressed) {
              handleColor = Color.WHITE;
            } else if (hovering) {
              handleColor = new Color(255, 255, 255);
            } else {
              handleColor = new Color(255, 255, 255, 190);
            }
            // Hover glow
            if (hovering || pressed) {
              g2.setColor(new Color(255, 255, 255, pressed ? 100 : 55));
              g2.fillRoundRect(handleX - 4, handleY - 4, handleW + 8, handleH + 8, 16, 16);
            }
            // Draw handle
            g2.setColor(handleColor);
            g2.fillRoundRect(handleX, handleY, handleW, handleH, 10, 10);
            // Draw three dots
            g2.setColor(new Color(160, 0, 0));
            if (vertical) {
              for (int i = 0; i < 3; i++) {
                g2.fillOval(handleX + 3, handleY + 15 + i * 10, 4, 4);
              }
            } else {
              for (int i = 0; i < 3; i++) {
                g2.fillOval(handleX + 15 + i * 10, handleY + 3, 4, 4);
              }
            }
            g2.dispose();
          }
        };
      }
    });
    frame.add(splitPane, BorderLayout.CENTER);
    frame.setSize(900, 550);
    frame.setLocationRelativeTo(null);
    // Restore divider position
    int savedLocation = prefs.getInt(DIVIDER_LOCATION, DEFAULT_DIVIDER_LOCATION);
    frame.setVisible(true);
    SwingUtilities.invokeLater(() -> splitPane.setDividerLocation(savedLocation));
    // Save divider position
    frame.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        saveDividerLocation(splitPane);
      }

      @Override
      public void windowClosed(WindowEvent e) {
        saveDividerLocation(splitPane);
      }
    });
  }

  private static void saveDividerLocation(JSplitPane splitPane) {
    int location = splitPane.getDividerLocation();
    prefs.putInt(DIVIDER_LOCATION, location);
    System.out.println("Saved divider location: " + location);
  }
}
