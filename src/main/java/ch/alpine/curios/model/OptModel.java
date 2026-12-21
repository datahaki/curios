// code by jph
package ch.alpine.curios.model;

import java.util.List;

import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.response.Model;

@ReflectionMarker
public class OptModel {
  @FieldSelectionCallback("models")
  public String name = "";

  @ReflectionMarker
  public static List<String> models() {
    return OllamaLocal.models().map(Model::getModelName).toList();
  }

  public OllamaChatRequest chatRequest() {
    return OllamaChatRequest.builder().withModel(name);
  }

  public OllamaGenerateRequest generateRequest() {
    return OllamaGenerateRequest.builder().withModel(name);
  }
}
