// code by gemini
package ch.alpine.curios.model.pane;

import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JComponent;
import javax.swing.JSplitPane;

import ch.alpine.curios.model.ChatMessage;
import ch.alpine.curios.model.MessageStack;
import ch.alpine.curios.model.Role;
import io.github.ollama4j.exceptions.OllamaException;

public class ChatPane {
  private final MessageStack messageStack;
  private final SystemPromptEditor promptEditor;
  private final TranscriptView transcriptView = new TranscriptView();
  private final OllamaChatRunner ollamaChatRunner = new OllamaChatRunner();
  private final JSplitPane jSplitPane;
  private String model;

  public ChatPane(MessageStack messageStack) {
    this.messageStack = messageStack;
    String initial = messageStack.getSystemMessage().orElse(null);
    promptEditor = new SystemPromptEditor(initial, this::restartIfChanged);
    jSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, promptEditor.jTextArea(), transcriptView.component());
    jSplitPane.setContinuousLayout(true);
    jSplitPane.setMinimumSize(new Dimension(100, 100));
    jSplitPane.setDividerLocation(100);
    messageStack.forEach(transcriptView::append);
  }

  private void restartIfChanged() {
    if (!messageStack.getSystemMessage().orElse("").equals(promptEditor.text()))
      restart();
  }

  private void restart() {
    clear();
    add(Role.SYSTEM, promptEditor.text());
  }

  public void setModel(String model) {
    boolean restart = this.model != null && !model.equals(this.model);
    this.model = model;
    if (restart)
      restart();
  }

  public void cancelActiveRequest() {
    ollamaChatRunner.cancel();
  }

  public boolean isBusy() {
    return ollamaChatRunner.isBusy();
  }

  public void setFontText(Font font) {
    transcriptView.setFontText(font);
  }

  public void setFontCode(Font font) {
    transcriptView.setFontCode(font);
  }

  public JComponent jComponent() {
    return jSplitPane;
  }

  public MessageStack messageStack() {
    return messageStack;
  }

  public void clear() {
    messageStack.clear();
    transcriptView.clear();
  }

  public void add(Role role, String message) {
    if (!message.isEmpty())
      transcriptView.append(messageStack.add(role, message));
  }

  public void buildNow() {
    try {
      add(Role.ASSISTANT, ollamaChatRunner.buildNow(messageStack, model));
    } catch (OllamaException e) {
      e.printStackTrace();
    }
  }

  public void buildNext() {
    ollamaChatRunner.buildNext(messageStack, model, new StreamCallbacks() {
      @Override
      public void onStart() {
        transcriptView.beginStreaming(Role.ASSISTANT);
      }

      @Override
      public void onToken(String token) {
        transcriptView.appendStreamingToken(token);
      }

      @Override
      public void onComplete(String answer) {
        ChatMessage message = messageStack.add(Role.ASSISTANT, answer);
        transcriptView.commitStreaming(message);
      }

      @Override
      public void onCancel() {
        transcriptView.abortStreaming();
      }

      @Override
      public void onError(Throwable throwable) {
        transcriptView.abortStreaming();
        throwable.printStackTrace();
      }
    });
  }
}
