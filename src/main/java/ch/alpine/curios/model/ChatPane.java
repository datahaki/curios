// code by jph
package ch.alpine.curios.model;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CancellationException;

import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingWorker;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import ch.alpine.curios.model.Segment.Kind;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.chat.OllamaChatMessage;
import io.github.ollama4j.models.chat.OllamaChatResponseModel;
import io.github.ollama4j.models.chat.OllamaChatResult;
import io.github.ollama4j.models.chat.OllamaChatTokenHandler;

public class ChatPane {
  private final JTextArea jTextArea = new JTextArea();
  private final JTextPane jTextPane = new JTextPane();
  private final JScrollPane jScrollPane;
  private final JSplitPane jSplitPane;
  private final StyledDocument styledDocument = jTextPane.getStyledDocument();
  private final MessageStack messageStack;
  private final Style master;
  private final Map<Role, Style> styles = new EnumMap<>(Role.class);
  private final Style code_base;
  private final Style code;
  // private final Style info;
  private String model = null;

  public ChatPane(MessageStack messageStack) {
    this.messageStack = messageStack;
    {
      Optional<String> optional = messageStack.getSystemMessage();
      if (optional.isPresent())
        jTextArea.setText(optional.orElseThrow());
      jTextArea.setLineWrap(true);
      jTextArea.setWrapStyleWord(true);
      jTextArea.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
      jTextArea.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
      jTextArea.addKeyListener(new KeyAdapter() {
        @Override
        public void keyPressed(KeyEvent keyEvent) {
          if (keyEvent.getKeyCode() == KeyEvent.VK_ENTER && //
              keyEvent.getModifiersEx() == 0) {
            keyEvent.consume();
            if (!messageStack.getSystemMessage().orElse("").equals(jTextArea.getText()))
              restart();
          }
        }
      });
    }
    jScrollPane = new JScrollPane(jTextPane, //
        ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, //
        ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    jSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, jTextArea, jScrollPane);
    jSplitPane.setContinuousLayout(true);
    // this is required in order to move the divider
    jSplitPane.setMinimumSize(new Dimension(100, 100));
    jSplitPane.setDividerLocation(100);
    // ---
    jTextPane.setEditable(false);
    // jTextArea.setPreferredSize(new Dimension(10, 10));
    // jTextPane.setPreferredSize(new Dimension(10, 10));
    master = styledDocument.addStyle("master", null);
    for (Role role : Role.values())
      styles.put(role, styledDocument.addStyle(role.toString(), master));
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
      code_base = styledDocument.addStyle("code_base", style);
      code = styledDocument.addStyle("code", code_base);
      StyleConstants.setBold(code, true);
      StyleConstants.setForeground(code, new Color(32, 32, 32));
    }
    // StyleConstants.setForeground(info, new Color(128, 128, 128));
    messageStack.forEach(this::append);
    // jTextPane.setCaretPosition(styledDocument.getLength());
  }

  private void restart() {
    clear();
    add(Role.SYSTEM, jTextArea.getText());
  }

  /** @param model */
  public void setModel(String model) {
    Objects.requireNonNull(model);
    boolean restart = Objects.nonNull(this.model) && !model.equals(this.model);
    this.model = model;
    // IO.println("set model: " + model + " restart=" + restart);
    if (restart)
      restart();
  }

  private SwingWorker<OllamaChatResult, Void> swingWorker;

  public void cancelActiveRequest() {
    if (Objects.nonNull(swingWorker))
      swingWorker.cancel(true);
  }

  public boolean isBusy() {
    return Objects.nonNull(swingWorker) //
        && !swingWorker.isDone();
  }

  public void setFontText(Font font) {
    StyleConstants.setFontFamily(master, font.getFamily());
    StyleConstants.setFontSize(master, font.getSize());
  }

  public void setFontCode(Font font) {
    StyleConstants.setFontFamily(code_base, font.getFamily());
    StyleConstants.setFontSize(code_base, font.getSize());
  }

  public void clear() {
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
    Role role = chatMessage.role();
    Style style = styles.get(role);
    if (role.equals(Role.ASSISTANT)) {
      List<Segment> list = Segment.parse(chatMessage.message());
      // append(timing.seconds().maps(DecimalForm._1) + "\n", info);
      AttributeSet attributeSet = style;
      for (Segment segment : list) {
        attributeSet = segment.kind().equals(Kind.CODE) ? code : style;
        append(segment.content(), attributeSet);
      }
      append("\n", attributeSet);
    } else
      append(chatMessage.message() + "\n", style);
  }

  private void append(String string, AttributeSet attributeSet) {
    try {
      styledDocument.insertString(styledDocument.getLength(), string, attributeSet);
    } catch (BadLocationException badLocationException) {
      badLocationException.printStackTrace();
    }
  }

  public JComponent jComponent() {
    return jSplitPane;
  }

  public MessageStack messageStack() {
    return messageStack;
  }

  public void buildNow() {
    try {
      OllamaChatResult ollamaChatResult = OllamaLocal.INSTANCE.ollama().chat(messageStack().build(model), null);
      String answer = ollamaChatResult.getResponseModel().getMessage().getResponse();
      add(Role.ASSISTANT, answer);
    } catch (OllamaException e) {
      e.printStackTrace();
    }
  }

  public void buildNext() {
    SwingWorker<OllamaChatResult, Void> current = new SwingWorker<>() {
      @Override
      protected OllamaChatResult doInBackground() throws Exception {
        return OllamaLocal.INSTANCE.ollama().chat(messageStack().build(model), new OllamaChatTokenHandler() {
          @Override
          public void accept(OllamaChatResponseModel ollamaChatResponseModel) {
            OllamaChatMessage ollamaChatMessage = ollamaChatResponseModel.getMessage();
            IO.print(ollamaChatMessage.getResponse());
          }
        });
      }

      @Override
      protected void done() {
        boolean isCurrent = swingWorker == this;
        if (isCurrent)
          swingWorker = null;
        if (isCancelled())
          return;
        try {
          OllamaChatResult ollamaChatResult = get();
          String answer = ollamaChatResult.getResponseModel().getMessage().getResponse();
          add(Role.ASSISTANT, answer);
        } catch (CancellationException ignored) {
          // Request was cancelled before completion.
        } catch (Exception exception) {
          // append("[Error: " + exception.getMessage() + "]\n", base);
          exception.printStackTrace();
        }
      }
    };
    swingWorker = current;
    current.execute();
  }
}
