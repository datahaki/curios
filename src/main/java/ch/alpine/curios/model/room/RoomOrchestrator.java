// code by gemini
package ch.alpine.curios.model.room;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ch.alpine.curios.model.OllamaLocal;
import io.github.ollama4j.Ollama;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.chat.OllamaChatMessage;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatResult;

class RoomOrchestrator {
  public record AgentSpec(String id, String model, String systemPrompt) {
  }

  public record RoomMessage(int turn, String speaker, String content, Instant at) {
  }

  public record RoomConfig(int maxTurns, int contextWindow, String passToken, String doneToken) {
  }

  @FunctionalInterface
  public interface TurnPolicy {
    AgentSpec nextSpeaker(List<AgentSpec> agents, List<RoomMessage> transcript, int turnIndex);
  }

  public static final class RoomTranscript {
    private final List<RoomMessage> messages = new ArrayList<>();

    public void append(int turn, String speaker, String content) {
      messages.add(new RoomMessage(turn, speaker, content, Instant.now()));
    }

    public List<RoomMessage> snapshot() {
      return List.copyOf(messages);
    }
  }

  public static final class RoleProjector {
    private final int windowSize;

    public RoleProjector(int windowSize) {
      this.windowSize = Math.max(1, windowSize);
    }

    public List<OllamaChatMessage> project(AgentSpec speaker, List<RoomMessage> transcript, String topic) {
      List<OllamaChatMessage> projected = new ArrayList<>();
      projected.add(new OllamaChatMessage(OllamaChatMessageRole.SYSTEM, speaker.systemPrompt() + "\nYou are " + speaker.id()
          + ". Reply concisely. Output PASS if you have nothing new to add, or DONE when consensus is reached."));
      int start = Math.max(0, transcript.size() - windowSize);
      StringBuilder log = new StringBuilder();
      log.append("Topic: ").append(topic).append("\n\nRoom transcript (recent):\n");
      for (int i = start; i < transcript.size(); i++) {
        RoomMessage m = transcript.get(i);
        log.append('[').append(m.speaker()).append("]: ").append(m.content()).append('\n');
      }
      log.append("\nYour turn as ").append(speaker.id()).append('.');
      projected.add(new OllamaChatMessage(OllamaChatMessageRole.USER, log.toString()));
      return projected;
    }
  }

  private final Ollama ollama;
  private final RoleProjector projector;
  private final TurnPolicy turnPolicy;
  private final RoomConfig config;

  public RoomOrchestrator(Ollama ollama, RoleProjector projector, TurnPolicy turnPolicy, RoomConfig config) {
    this.ollama = ollama;
    this.projector = projector;
    this.turnPolicy = turnPolicy;
    this.config = config;
  }

  public List<RoomMessage> run(String topic, String openingPrompt, List<AgentSpec> agents) throws OllamaException {
    RoomTranscript transcript = new RoomTranscript();
    transcript.append(0, "User", openingPrompt);
    int consecutivePasses = 0;
    for (int turn = 1; turn <= config.maxTurns(); turn++) {
      AgentSpec speaker = turnPolicy.nextSpeaker(agents, transcript.snapshot(), turn);
      List<OllamaChatMessage> messages = projector.project(speaker, transcript.snapshot(), topic);
      OllamaChatRequest request = OllamaChatRequest.builder().withModel(speaker.model()).withMessages(messages).build();
      OllamaChatResult result = ollama.chat(request, null);
      String reply = extractReply(result).trim();
      IO.println(reply);
      transcript.append(turn, speaker.id(), reply);
      if (reply.equals(config.doneToken()))
        break;
      if (reply.equals(config.passToken()))
        consecutivePasses++;
      else
        consecutivePasses = 0;
      if (consecutivePasses >= agents.size())
        break;
    }
    return transcript.snapshot();
  }

  private static String extractReply(OllamaChatResult result) {
    if (result == null || result.getResponseModel().getMessage() == null || result.getResponseModel().getMessage().getResponse() == null)
      return "";
    return result.getResponseModel().getMessage().getResponse();
  }

  static void main() throws OllamaException {
    String model = "qwen2.5-coder";
    model = "llama3";
    List<RoomOrchestrator.AgentSpec> agents = List.of(new RoomOrchestrator.AgentSpec("Architect", model, "Focus on boundaries, invariants, and failure modes."),
        new RoomOrchestrator.AgentSpec("Implementer", model, "Focus on concrete Java APIs, edge cases, and minimal diffs."),
        new RoomOrchestrator.AgentSpec("Critic", model, "Challenge assumptions, spot loops, and verify termination."));
    RoomOrchestrator.TurnPolicy roundRobin = (list, log, turn) -> list.get((turn - 1) % list.size());
    RoomOrchestrator.RoomConfig config = new RoomOrchestrator.RoomConfig(9, 12, "PASS", "DONE");
    Ollama ollama = OllamaLocal.INSTANCE.ollama();
    var orchestrator = new RoomOrchestrator(ollama, new RoomOrchestrator.RoleProjector(12), roundRobin, config);
    var history = orchestrator.run("Eventual consistency in local caches", "Propose a cache invalidation strategy.", agents);
  }
}
