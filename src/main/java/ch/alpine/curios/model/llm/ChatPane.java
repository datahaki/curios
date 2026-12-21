package ch.alpine.curios.model.llm;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JTextPane;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import ch.alpine.curios.model.ChatMessage;
import ch.alpine.curios.model.MessageStack;
import ch.alpine.curios.model.Role;

class ChatPane {
  private final JTextPane jTextPane = new JTextPane();
  private final StyledDocument styledDocument = jTextPane.getStyledDocument();
  private final MessageStack messageStack;
  private final Style master;
  private final Map<Role, Style> styles = new EnumMap<>(Role.class);
  // private final Style code;
  // private final Style info;

  public ChatPane(MessageStack messageStack) {
    this.messageStack = messageStack;
    jTextPane.setEditable(false);
    jTextPane.setPreferredSize(new Dimension(400, 400));
    master = styledDocument.addStyle("master", null);
    for (Role role : Role.values())
      styles.put(role, styledDocument.addStyle(role.toString(), master));
    // code = styledDocument.addStyle("code", master);
    // info = styledDocument.addStyle("info", master);
    {
      Style style = styles.get(Role.SYSTEM);
      StyleConstants.setItalic(style, true);
      StyleConstants.setForeground(style, new Color(160, 160, 160));
    }
    {
      Style style = styles.get(Role.USER);
      StyleConstants.setBold(style, true);
      StyleConstants.setForeground(style, new Color(0, 128, 0));
    }
    {
      Style style = styles.get(Role.ASSISTANT);
      StyleConstants.setForeground(style, new Color(32, 32, 32));
    }
    // StyleConstants.setBold(code, true);
    // StyleConstants.setForeground(code, new Color(32, 32, 32));
    // StyleConstants.setForeground(info, new Color(128, 128, 128));
    for (ChatMessage chatMessage : messageStack) {
      append(chatMessage);
    }
  }

  void setFont(Font font) {
    StyleConstants.setFontFamily(master, font.getFamily());
    StyleConstants.setFontSize(master, font.getSize());
  }

  void clear() {
    messageStack.clear();
    try {
      styledDocument.remove(0, styledDocument.getLength());
    } catch (BadLocationException badLocationException) {
      badLocationException.printStackTrace();
    }
  }

  public void add(Role user, String message) {
    if (!message.isEmpty()) {
      ChatMessage chatMessage = messageStack.add(user, message);
      append(chatMessage);
      jTextPane.setCaretPosition(styledDocument.getLength());
    }
  }

  private void append(ChatMessage chatMessage) {
    // List<Segment> list = Segment.parse(answer);
    // append(timing.seconds().maps(DecimalForm._1) + "\n", info);
    // AttributeSet attributeSet = base;
    // for (Segment segment : list) {
    // attributeSet = segment.kind().equals(Kind.CODE) ? code : base;
    // append(segment.content(), attributeSet);
    // }
    // append("\n", attributeSet);
    append(chatMessage.message() + "\n", styles.get(chatMessage.role()));
  }

  private void append(String string, AttributeSet attributeSet) {
    try {
      styledDocument.insertString(styledDocument.getLength(), string, attributeSet);
    } catch (BadLocationException badLocationException) {
      badLocationException.printStackTrace();
    }
  }

  public JTextPane jTextPane() {
    return jTextPane;
  }

  public MessageStack messageStack() {
    return messageStack;
  }

  public boolean isEmpty() {
    return messageStack.isEmpty();
  }
}
