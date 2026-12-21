// code by jph
package ch.alpine.curios.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import io.github.ollama4j.models.chat.OllamaChatRequest;

public class MessageStack implements Iterable<ChatMessage>, Serializable {
  private final List<ChatMessage> list = new ArrayList<>();

  public boolean isEmpty() {
    return list.isEmpty();
  }

  public void clear() {
    list.clear();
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

  public OllamaChatRequest build(String model) {
    OllamaChatRequest chatRequest = OllamaChatRequest.builder().withModel(model);
    return append(chatRequest).build();
  }

  private OllamaChatRequest append(OllamaChatRequest ollamaChatRequest) {
    for (ChatMessage chatMessage : list)
      ollamaChatRequest.withMessage(chatMessage.role().ollamaChatMessageRole, chatMessage.message());
    return ollamaChatRequest;
  }

  public Optional<String> getSystemMessage() {
    return list.stream() //
        .filter(cm -> cm.role().equals(Role.SYSTEM)) //
        .map(ChatMessage::message).findFirst();
  }

  public int size() {
    return list.size();
  }
}
