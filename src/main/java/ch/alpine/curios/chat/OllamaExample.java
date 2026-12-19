// code by jph
package ch.alpine.curios.chat;

import java.util.List;
import java.util.Scanner;

import io.github.ollama4j.Ollama;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatResult;
import io.github.ollama4j.models.response.Model;

public class OllamaExample {
  static void main() throws OllamaException {
    // Initialize Ollama client
    Ollama ollama = new Ollama(StaticHelper.HOST);
    // Configure timeout
    ollama.setRequestTimeoutSeconds(StaticHelper.TIMEOUT_SECONDS);
    System.out.println("Connecting to Ollama...");
    // Check connection
    if (!ollama.ping()) {
      throw new IllegalStateException("Cannot connect to Ollama at " + StaticHelper.HOST);
    }
    System.out.println("Connected!");
    try (Scanner scanner = new Scanner(System.in)) {
      List<Model> list = ollama.listModels();
      int count = 0;
      for (Model model : list) {
        IO.println(count + " = " + model.getModelName());
        ++count;
      }
      String input = scanner.nextLine().trim();
      int choice = Integer.parseInt(input);
      String MODEL = list.get(choice).getModelName();
      System.out.println("Model: " + MODEL);
      System.out.println();
      System.out.println("Enter /exit to quit.");
      System.out.println("--------------------------------");
      // Initial conversation request
      OllamaChatRequest builder = OllamaChatRequest.builder().withModel(MODEL);
      // Add system prompt
      OllamaChatRequest request = builder.withMessage(OllamaChatMessageRole.SYSTEM, "You are a helpful assistant. Answer clearly and concisely.").build();
      OllamaChatResult result = null;
      while (true) {
        System.out.print("\nYou: ");
        input = scanner.nextLine().trim();
        if (input.isEmpty()) {
          continue;
        }
        if (input.equalsIgnoreCase("/exit")) {
          break;
        }
        try {
          // Construct next request
          if (result == null) {
            request = builder.withMessage(OllamaChatMessageRole.USER, input).build();
          } else {
            request = builder.withMessages(result.getChatHistory()).withMessage(OllamaChatMessageRole.USER, input).build();
          }
          System.out.println("\nAssistant: ");
          // Send request
          result = ollama.chat(request, null);
          // Print response
          String answer = result.getResponseModel().getMessage().getResponse();
          System.out.println(answer);
        } catch (Exception e) {
          System.err.println("\nRequest failed: " + e.getMessage());
          // Keep the previous conversation history.
        }
      }
    }
    System.out.println("\nGoodbye!");
  }
}
