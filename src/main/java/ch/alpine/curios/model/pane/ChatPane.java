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
  private final TranscriptView transcript = new TranscriptView();
  private final OllamaChatRunner runner = new OllamaChatRunner();
  private final JSplitPane splitPane;
  private String model;

  public ChatPane(MessageStack messageStack) {
    this.messageStack = messageStack;
    String initial = messageStack.getSystemMessage().orElse(null);
    promptEditor = new SystemPromptEditor(initial, this::restartIfChanged);
    splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, promptEditor.textArea(), transcript.component());
    splitPane.setContinuousLayout(true);
    splitPane.setMinimumSize(new Dimension(100, 100));
    splitPane.setDividerLocation(100);
    messageStack.forEach(transcript::append);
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
    runner.cancel();
  }

  public boolean isBusy() {
    return runner.isBusy();
  }

  public void setFontText(Font font) {
    transcript.setFontText(font);
  }

  public void setFontCode(Font font) {
    transcript.setFontCode(font);
  }

  public JComponent jComponent() {
    return splitPane;
  }

  public MessageStack messageStack() {
    return messageStack;
  }

  public void clear() {
    messageStack.clear();
    transcript.clear();
  }

  public void add(Role role, String message) {
    if (!message.isEmpty())
      transcript.append(messageStack.add(role, message));
  }

  public void buildNow() {
    try {
      add(Role.ASSISTANT, runner.buildNow(messageStack, model));
    } catch (OllamaException e) {
      e.printStackTrace();
    }
  }

  public void buildNext() {
    runner.buildNext(messageStack, model, new OllamaChatRunner.StreamCallbacks() {
      @Override
      public void onStart() {
        transcript.beginStreaming(Role.ASSISTANT);
      }

      @Override
      public void onToken(String token) {
        transcript.appendStreamingToken(token);
      }

      @Override
      public void onComplete(String answer) {
        ChatMessage message = messageStack.add(Role.ASSISTANT, answer);
        transcript.commitStreaming(message);
      }

      @Override
      public void onCancel() {
        transcript.abortStreaming();
      }

      @Override
      public void onError(Throwable error) {
        transcript.abortStreaming();
        error.printStackTrace();
      }
    });
  }
}
