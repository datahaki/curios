// code by gemini
package ch.alpine.curios.model.pane;

import java.util.List;
import java.util.concurrent.CancellationException;

import javax.swing.SwingWorker;

import ch.alpine.curios.model.MessageStack;
import ch.alpine.curios.model.OllamaLocal;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.chat.OllamaChatMessage;
import io.github.ollama4j.models.chat.OllamaChatResult;

public class OllamaChatRunner {
  private SwingWorker<OllamaChatResult, String> worker;

  public interface StreamCallbacks {
    void onStart();

    void onToken(String token);

    void onComplete(String answer);

    void onCancel();

    void onError(Throwable error);
  }

  public boolean isBusy() {
    return worker != null && !worker.isDone();
  }

  public void cancel() {
    if (worker != null)
      worker.cancel(true);
  }

  public String buildNow(MessageStack stack, String model) throws OllamaException {
    OllamaChatResult result = OllamaLocal.INSTANCE.ollama().chat(stack.build(model), null);
    return result.getResponseModel().getMessage().getResponse();
  }

  public void buildNext(MessageStack stack, String model, StreamCallbacks callbacks) {
    SwingWorker<OllamaChatResult, String> current = new SwingWorker<>() {
      @Override
      protected OllamaChatResult doInBackground() throws Exception {
        return OllamaLocal.INSTANCE.ollama().chat(stack.build(model), response -> {
          if (isCancelled())
            return;
          OllamaChatMessage msg = response.getMessage();
          String token = msg.getResponse();
          if (token != null && !token.isEmpty())
            publish(token);
        });
      }

      @Override
      protected void process(List<String> chunks) {
        if (isCancelled() || worker != this)
          return;
        for (String token : chunks)
          callbacks.onToken(token);
      }

      @Override
      protected void done() {
        if (worker == this)
          worker = null;
        if (isCancelled()) {
          callbacks.onCancel();
          return;
        }
        try {
          String answer = get().getResponseModel().getMessage().getResponse();
          callbacks.onComplete(answer);
        } catch (CancellationException ignored) {
          callbacks.onCancel();
        } catch (Exception e) {
          callbacks.onError(e);
        }
      }
    };
    worker = current;
    callbacks.onStart();
    current.execute();
  }
}
