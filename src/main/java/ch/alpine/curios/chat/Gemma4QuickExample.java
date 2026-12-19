package ch.alpine.curios.chat;

import java.io.File;
import java.util.List;

import io.github.ollama4j.Ollama;
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.response.OllamaResult;

public class Gemma4QuickExample {
  public static void main(String[] args) throws Exception {
    Ollama ollama = new Ollama("http://localhost:11434/");
    ollama.setRequestTimeoutSeconds(120);

    OllamaGenerateRequest request = OllamaGenerateRequest.builder()
      .withModel("gemma4")
      .withPrompt("Describe this image in detail.")
      .withImages(List.of(new File("/path/to/image.png")))
      .build();

    OllamaResult result = ollama.generate(request, null);
    System.out.println(result.getResponse());
  }
}