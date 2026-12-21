// code by jph
package ch.alpine.curios.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import io.github.ollama4j.models.chat.OllamaChatRequest;

public class MessageStack implements Serializable {
  private final List<ChatMessage> list = new ArrayList<>();

  public void clear() {
    list.clear();
  }

  public void add(Role role, String message) {
    list.add(new ChatMessage(role, message));
  }

  public void append(OllamaChatRequest ollamaChatRequest) {
    for (ChatMessage chatMessage : list)
      ollamaChatRequest.withMessage(chatMessage.role().ollamaChatMessageRole, chatMessage.message());
  }
}
