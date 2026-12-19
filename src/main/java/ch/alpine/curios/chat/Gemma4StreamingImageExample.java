package ch.alpine.curios.chat;

import java.io.File;
import java.util.List;

import io.github.ollama4j.Ollama;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatResult;

public class Gemma4StreamingImageExample {
  public static void main(String[] args) throws Exception {
    Ollama ollama = new Ollama("http://localhost:11434/");
    ollama.setRequestTimeoutSeconds(180);

    File imageFile = new File("/path/to/image.png");

    OllamaChatRequest request = OllamaChatRequest.builder()
      .withModel("gemma4")
      .withMessage(
        OllamaChatMessageRole.USER,
        "Describe this image step by step.",
        null,
        List.of(imageFile))
      .build();

    // Check Ollama.chat(...) overloads in 1.1.7 for the exact token-callback type
    // (e.g., a Consumer<String> / stream handler / boolean stream flag).
    OllamaChatResult result = ollama.chat(request, token -> {
      System.out.print(token);
      System.out.flush();
    });

    System.out.println();
    
    if (result != null && result.getResponseModel() != null)
      System.out.println("\n[Final length: " + result.getResponseModel().getMessage().getResponse().length() + "]");
    
  }
}
