// code by jph
package ch.alpine.curios.model;

import io.github.ollama4j.models.chat.OllamaChatMessageRole;

public enum Role {
  SYSTEM(OllamaChatMessageRole.SYSTEM),
  USER(OllamaChatMessageRole.USER),
  ASSISTANT(OllamaChatMessageRole.ASSISTANT),
  TOOL(OllamaChatMessageRole.TOOL);

  final OllamaChatMessageRole ollamaChatMessageRole;

  private Role(OllamaChatMessageRole ollamaChatMessageRole) {
    this.ollamaChatMessageRole = ollamaChatMessageRole;
  }
}
