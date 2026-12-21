// code by jph
package ch.alpine.curios.model;

import java.util.stream.Stream;

import io.github.ollama4j.Ollama;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.response.Model;

/** hardcode localhost */
public enum OllamaLocal {
  INSTANCE;

  private static final String HOST = "http://localhost:11434/";
  private static final int TIMEOUT_SECONDS = 300;
  // ---
  private final Ollama ollama;

  private OllamaLocal() {
    ollama = new Ollama(HOST);
    ollama.setRequestTimeoutSeconds(TIMEOUT_SECONDS);
    try {
      if (!ollama.ping())
        throw new IllegalStateException("Cannot connect to Ollama at " + HOST);
    } catch (OllamaException ollamaException) {
      ollamaException.printStackTrace();
    }
  }

  public Ollama ollama() {
    return ollama;
  }

  public static Stream<Model> models() {
    try {
      return INSTANCE.ollama.listModels().stream();
    } catch (OllamaException ollamaException) {
      ollamaException.printStackTrace();
    }
    return Stream.of();
  }
}
