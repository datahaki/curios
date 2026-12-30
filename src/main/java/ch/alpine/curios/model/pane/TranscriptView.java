// code by gemini
package ch.alpine.curios.model.pane;

import java.awt.Color;
import java.awt.Font;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import ch.alpine.curios.model.ChatMessage;
import ch.alpine.curios.model.Role;
import ch.alpine.curios.model.Segment;
import ch.alpine.curios.model.Segment.Kind;

public class TranscriptView {
  private final JTextPane jTextPane = new JTextPane();
  private final JScrollPane jScrollPane;
  private final StyledDocument doc = jTextPane.getStyledDocument();
  private final Style master;
  private final Map<Role, Style> styles = new EnumMap<>(Role.class);
  private final Style codeBase;
  private final Style code;
  private int streamStart = -1;
  private Role streamRole;
  private boolean inCodeFence;
  private boolean atLineStart = true;
  private final StringBuilder fenceBuffer = new StringBuilder(4);
  private final StringBuilder streamedText = new StringBuilder();

  public TranscriptView() {
    jTextPane.setEditable(false);
    jScrollPane = new JScrollPane(jTextPane, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    master = doc.addStyle("master", null);
    for (Role role : Role.values())
      styles.put(role, doc.addStyle(role.toString(), master));
    configureStyles();
    codeBase = doc.addStyle("code_base", styles.get(Role.ASSISTANT));
    code = doc.addStyle("code", codeBase);
    StyleConstants.setBold(code, true);
    StyleConstants.setForeground(code, new Color(32, 32, 32));
  }

  private void configureStyles() {
    Style system = styles.get(Role.SYSTEM);
    StyleConstants.setItalic(system, true);
    StyleConstants.setForeground(system, new Color(160, 160, 160));
    Style user = styles.get(Role.USER);
    StyleConstants.setBold(user, true);
    StyleConstants.setForeground(user, new Color(0, 128, 0));
    Style assistant = styles.get(Role.ASSISTANT);
    StyleConstants.setForeground(assistant, new Color(32, 32, 32));
  }

  public JComponent component() {
    return jScrollPane;
  }

  public void setFontText(Font font) {
    StyleConstants.setFontFamily(master, font.getFamily());
    StyleConstants.setFontSize(master, font.getSize());
  }

  public void setFontCode(Font font) {
    StyleConstants.setFontFamily(codeBase, font.getFamily());
    StyleConstants.setFontSize(codeBase, font.getSize());
  }

  public void clear() {
    resetStreamState();
    try {
      doc.remove(0, doc.getLength());
    } catch (BadLocationException e) {
      e.printStackTrace();
    }
  }

  public void beginStreaming(Role role) {
    abortStreaming();
    streamRole = role;
    streamStart = doc.getLength();
    inCodeFence = false;
    atLineStart = true;
    fenceBuffer.setLength(0);
    streamedText.setLength(0);
  }

  public void appendStreamingToken(String token) {
    if (streamStart < 0 || token == null || token.isEmpty())
      return;
    streamedText.append(token);
    Style baseStyle = styles.get(streamRole);
    for (int i = 0; i < token.length(); i++)
      consumeStreamChar(token.charAt(i), baseStyle);
    scrollToEnd();
  }

  private void consumeStreamChar(char ch, Style baseStyle) {
    if (ch == '`' && (fenceBuffer.length() > 0 || atLineStart)) {
      fenceBuffer.append(ch);
      if (fenceBuffer.length() == 3) {
        Style fenceStyle = inCodeFence ? code : baseStyle;
        insert(fenceBuffer.toString(), fenceStyle);
        inCodeFence = !inCodeFence;
        fenceBuffer.setLength(0);
        atLineStart = false;
      }
      return;
    }
    if (fenceBuffer.length() > 0) {
      insert(fenceBuffer.toString(), activeStreamStyle(baseStyle));
      fenceBuffer.setLength(0);
    }
    insert(String.valueOf(ch), activeStreamStyle(baseStyle));
    if (ch == '\n')
      atLineStart = true;
    else if (ch != ' ' && ch != '\t')
      atLineStart = false;
  }

  private Style activeStreamStyle(Style baseStyle) {
    return streamRole == Role.ASSISTANT && inCodeFence ? code : baseStyle;
  }

  public void commitStreaming(ChatMessage finalMessage) {
    if (streamStart < 0) {
      append(finalMessage);
      return;
    }
    String streamed = streamedText.toString();
    boolean exactMatch = !inCodeFence && fenceBuffer.length() == 0 && streamed.equals(finalMessage.message());
    if (exactMatch) {
      resetStreamState();
      insert("\n", activeStreamStyle(styles.get(finalMessage.role())));
      scrollToEnd();
      return;
    }
    replaceStreamSpanWith(finalMessage);
  }

  public void abortStreaming() {
    if (streamStart < 0)
      return;
    int start = streamStart;
    int length = doc.getLength() - start;
    resetStreamState();
    try {
      if (length > 0)
        doc.remove(start, length);
    } catch (BadLocationException e) {
      e.printStackTrace();
    }
  }

  private void replaceStreamSpanWith(ChatMessage finalMessage) {
    int start = streamStart;
    int length = doc.getLength() - start;
    resetStreamState();
    try {
      if (length > 0)
        doc.remove(start, length);
    } catch (BadLocationException e) {
      e.printStackTrace();
    }
    append(finalMessage);
  }

  private void resetStreamState() {
    streamStart = -1;
    streamRole = null;
    inCodeFence = false;
    atLineStart = true;
    fenceBuffer.setLength(0);
    streamedText.setLength(0);
  }

  public void append(ChatMessage message) {
    Role role = message.role();
    Style style = styles.get(role);
    if (role == Role.ASSISTANT) {
      AttributeSet attrs = style;
      for (Segment segment : Segment.parse(message.message())) {
        attrs = segment.kind() == Kind.CODE ? code : style;
        insert(segment.content(), attrs);
      }
      insert("\n", attrs);
    } else
      insert(message.message() + "\n", style);
    scrollToEnd();
  }

  private void insert(String text, AttributeSet attrs) {
    try {
      doc.insertString(doc.getLength(), text, attrs);
    } catch (BadLocationException e) {
      e.printStackTrace();
    }
  }

  private void scrollToEnd() {
    jTextPane.setCaretPosition(doc.getLength());
  }
}
