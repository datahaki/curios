// code by jph
package ch.alpine.curios.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import io.github.ollama4j.models.chat.OllamaChatRequest;

public class MessageStack implements Iterable<ChatMessage>, Serializable {
  private String model;
  private final List<ChatMessage> list = new ArrayList<>();

  public void setModel(String model) {
    if (!model.equals(this.model)) {
      this.model = model;
      clear();
    }
  }

  public void clear() {
    list.clear();
  }

  public boolean isEmpty() {
    return list.isEmpty();
  }

  public ChatMessage add(Role role, String message) {
    ChatMessage chatMessage = new ChatMessage(role, message);
    list.add(chatMessage);
    return chatMessage;
  }

  @Override
  public Iterator<ChatMessage> iterator() {
    return list.listIterator();
  }

  public OllamaChatRequest build() {
    OllamaChatRequest chatRequest = OllamaChatRequest.builder().withModel(model);
    return append(chatRequest).build();
  }

  private OllamaChatRequest append(OllamaChatRequest ollamaChatRequest) {
    for (ChatMessage chatMessage : list)
      ollamaChatRequest.withMessage(chatMessage.role().ollamaChatMessageRole, chatMessage.message());
    return ollamaChatRequest;
  }

  public Optional<String> getSystemRole() {
    return list.stream() //
        .filter(cm -> cm.role().equals(Role.SYSTEM)) //
        .findFirst().map(cm -> cm.message());
  }
}
