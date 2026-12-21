// code by jph
package ch.alpine.curios.model.llm;

import java.util.Objects;

import ch.alpine.curios.model.OllamaLocal;
import ch.alpine.curios.model.OptRole;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatResult;

class OllamaAgent {
  public final OptRole optRole = new OptRole();
  private OllamaChatResult result = null;

  public String reply(OllamaChatRequest ocr, String... messages) throws OllamaException {
    if (Objects.isNull(result)) {
      ocr.withMessage(OllamaChatMessageRole.SYSTEM, optRole.text.toString());
    } else
      ocr.withMessages(result.getChatHistory());
    for (String string : messages)
      ocr = ocr.withMessage(OllamaChatMessageRole.USER, string);
    OllamaChatResult ollamaChatResult = OllamaLocal.INSTANCE.ollama().chat(ocr.build(), null);
    return ollamaChatResult.getResponseModel().getMessage().getResponse();
  }

  public void reset() {
    result = null;
  }
}
