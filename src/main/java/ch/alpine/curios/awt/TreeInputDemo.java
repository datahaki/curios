// code by chatgpt
package ch.alpine.curios.awt;

import java.awt.BorderLayout;
import java.awt.Component;

import javax.swing.AbstractCellEditor;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeCellEditor;
import javax.swing.tree.TreeCellRenderer;

public class TreeInputDemo {
  static void createUI() {
    DefaultMutableTreeNode root = new DefaultMutableTreeNode("Configuration");
    DefaultMutableTreeNode network = new DefaultMutableTreeNode("Network");
    network.add(new DefaultMutableTreeNode(new Entry("Host", "localhost")));
    network.add(new DefaultMutableTreeNode(new Entry("Port", "8080")));
    network.add(new DefaultMutableTreeNode(new Entry("Timeout", "5000")));
    DefaultMutableTreeNode display = new DefaultMutableTreeNode("Display");
    display.add(new DefaultMutableTreeNode(new Entry("Width", "1920")));
    display.add(new DefaultMutableTreeNode(new Entry("Height", "1080")));
    root.add(network);
    root.add(display);
    JTree tree = new JTree(root);
    tree.setRootVisible(false);
    tree.setShowsRootHandles(true);
    tree.setCellRenderer(new EntryRenderer());
    tree.setCellEditor(new EntryEditor());
    tree.setEditable(true);
    tree.setRowHeight(26);
    // Expand all nodes
    for (int i = 0; i < tree.getRowCount(); i++) {
      tree.expandRow(i);
    }
    JFrame frame = new JFrame("Tree Input Demo");
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.add(new JScrollPane(tree));
    frame.setSize(400, 300);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }

  // Data model for an entry
  static class Entry {
    String name;
    String value;

    Entry(String name, String value) {
      this.name = name;
      this.value = value;
    }

    @Override
    public String toString() {
      return name;
    }
  }

  // Renderer: label + text field
  static class EntryRenderer extends JPanel implements TreeCellRenderer {
    JLabel label = new JLabel();
    JTextField field = new JTextField(12);

    EntryRenderer() {
      setLayout(new BorderLayout(8, 0));
      add(label, BorderLayout.WEST);
      add(field, BorderLayout.CENTER);
    }

    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
      DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
      if (node.getUserObject() instanceof Entry entry) {
        label.setText(entry.name);
        field.setText(entry.value);
        field.setEditable(false);
        setBackground(selected ? UIManager.getColor("Tree.selectionBackground") : tree.getBackground());
        setOpaque(true);
      } else {
        label.setText(node.toString());
        field.setText("");
        setOpaque(false);
      }
      return this;
    }
  }

  // Editor: label + actual editable text field
  static class EntryEditor extends AbstractCellEditor implements TreeCellEditor {
    JPanel panel = new JPanel(new BorderLayout(8, 0));
    JLabel label = new JLabel();
    JTextField field = new JTextField(12);
    DefaultMutableTreeNode currentNode;

    EntryEditor() {
      panel.add(label, BorderLayout.WEST);
      panel.add(field, BorderLayout.CENTER);
    }

    @Override
    public Component getTreeCellEditorComponent(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf, int row) {
      currentNode = (DefaultMutableTreeNode) value;
      Entry entry = (Entry) currentNode.getUserObject();
      label.setText(entry.name);
      field.setText(entry.value);
      return panel;
    }

    @Override
    public Object getCellEditorValue() {
      Entry entry = (Entry) currentNode.getUserObject();
      entry.value = field.getText();
      return entry;
    }
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(TreeInputDemo::createUI);
  }
}
