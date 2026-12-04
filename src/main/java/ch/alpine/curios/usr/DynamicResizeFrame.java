// code by gemini
package ch.alpine.curios.usr;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import ch.alpine.bridge.awt.AwtUtil;
import ch.alpine.bridge.pro.WindowProvider;

class DynamicResizeFrame extends JFrame implements WindowProvider {
  private static final int EDGE_MARGIN = 6;
  private static final int LEFT = 1;
  private static final int RIGHT = 2;
  private static final int TOP = 4;
  private static final int BOTTOM = 8;
  private final Dimension minSize;
  private final ResizeController controller = new ResizeController();
  private final ContainerAdapter binder = new ContainerAdapter() {
    @Override
    public void componentAdded(ContainerEvent e) {
      bind(e.getChild());
    }
  };
  private int activeMask;
  private Point dragStartScreen;
  private Rectangle startBounds;

  public DynamicResizeFrame() {
    this.minSize = new Dimension(240, 160);
    setUndecorated(true);
    setSize(480, 320);
    setLocationRelativeTo(null);
    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(new Color(30, 39, 46));
    setContentPane(root);
    bind(root);
    AwtUtil.ctrlW(this);
  }

  public void bind(Component comp) {
    comp.addMouseListener(controller);
    comp.addMouseMotionListener(controller);
    if (comp instanceof Container container) {
      container.addContainerListener(binder);
      for (Component child : container.getComponents()) {
        bind(child);
      }
    }
  }

  private int edgeMaskAt(MouseEvent e) {
    Point p = SwingUtilities.convertPoint((Component) e.getSource(), e.getPoint(), this);
    int mask = 0;
    if (p.x <= EDGE_MARGIN)
      mask |= LEFT;
    else if (p.x >= getWidth() - EDGE_MARGIN)
      mask |= RIGHT;
    if (p.y <= EDGE_MARGIN)
      mask |= TOP;
    else if (p.y >= getHeight() - EDGE_MARGIN)
      mask |= BOTTOM;
    return mask;
  }

  private static int cursorFor(int mask) {
    return switch (mask) {
    case TOP | LEFT -> Cursor.NW_RESIZE_CURSOR;
    case TOP | RIGHT -> Cursor.NE_RESIZE_CURSOR;
    case BOTTOM | LEFT -> Cursor.SW_RESIZE_CURSOR;
    case BOTTOM | RIGHT -> Cursor.SE_RESIZE_CURSOR;
    case TOP -> Cursor.N_RESIZE_CURSOR;
    case BOTTOM -> Cursor.S_RESIZE_CURSOR;
    case LEFT -> Cursor.W_RESIZE_CURSOR;
    case RIGHT -> Cursor.E_RESIZE_CURSOR;
    default -> Cursor.DEFAULT_CURSOR;
    };
  }

  private void resizeFrom(Point screenPoint) {
    int dx = screenPoint.x - dragStartScreen.x;
    int dy = screenPoint.y - dragStartScreen.y;
    int x = startBounds.x;
    int y = startBounds.y;
    int w = startBounds.width;
    int h = startBounds.height;
    if ((activeMask & RIGHT) != 0) {
      w = Math.max(minSize.width, startBounds.width + dx);
    } else if ((activeMask & LEFT) != 0) {
      int nextW = Math.max(minSize.width, startBounds.width - dx);
      x = startBounds.x + (startBounds.width - nextW);
      w = nextW;
    }
    if ((activeMask & BOTTOM) != 0) {
      h = Math.max(minSize.height, startBounds.height + dy);
    } else if ((activeMask & TOP) != 0) {
      int nextH = Math.max(minSize.height, startBounds.height - dy);
      y = startBounds.y + (startBounds.height - nextH);
      h = nextH;
    }
    setBounds(x, y, w, h);
  }

  private final class ResizeController extends MouseAdapter {
    @Override
    public void mouseMoved(MouseEvent e) {
      setCursor(Cursor.getPredefinedCursor(cursorFor(edgeMaskAt(e))));
    }

    @Override
    public void mousePressed(MouseEvent e) {
      activeMask = edgeMaskAt(e);
      if (activeMask != 0) {
        dragStartScreen = e.getLocationOnScreen();
        startBounds = getBounds();
      }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
      if (activeMask != 0 && dragStartScreen != null && startBounds != null) {
        resizeFrom(e.getLocationOnScreen());
      }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
      activeMask = 0;
      dragStartScreen = null;
      startBounds = null;
      setCursor(Cursor.getPredefinedCursor(cursorFor(edgeMaskAt(e))));
    }

    @Override
    public void mouseExited(MouseEvent e) {
      if (dragStartScreen == null) {
        setCursor(Cursor.getDefaultCursor());
      }
    }
  }

  @Override
  public Window getWindow() {
    return this;
  }

  static void main() {
    new DynamicResizeFrame().runStandalone();
  }
}
