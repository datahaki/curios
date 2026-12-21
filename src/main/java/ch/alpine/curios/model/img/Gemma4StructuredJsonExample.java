// code by gemini
package ch.alpine.curios.model.img;

import java.io.File;
import java.util.List;
import java.util.Map;

import io.github.ollama4j.Ollama;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatResult;
import io.github.ollama4j.utils.OptionsBuilder;

class Gemma4StructuredJsonExample {
  public static void main(String[] args) throws Exception {
    Ollama ollama = new Ollama("http://localhost:11434/");
    ollama.setRequestTimeoutSeconds(120);
    Map<String, Object> format = Map.of("type", "object", "properties", Map.of("summary", Map.of("type", "string"), "colors",
        Map.of("type", "array", "items", Map.of("type", "string")), "estimated_objects", Map.of("type", "integer")), "required",
        List.of("summary", "colors", "estimated_objects"));
    OllamaChatRequest request = OllamaChatRequest.builder().withModel("gemma4")
        .withMessage(OllamaChatMessageRole.USER, "Analyze this image and return JSON matching the schema.", null, List.of(new File("/path/to/image.png")))
        .withOptions(new OptionsBuilder().setTemperature(0.0f).build()).withFormat(format).build();
    OllamaChatResult result = ollama.chat(request, null);
    String json = result.getResponseModel().getMessage().getResponse();
    System.out.println(json);
  }
}
