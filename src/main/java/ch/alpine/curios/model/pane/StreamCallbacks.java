// code by gemini
package ch.alpine.curios.model.pane;

public interface StreamCallbacks {
  void onStart();

  void onToken(String token);

  void onComplete(String answer);

  void onCancel();

  void onError(Throwable throwable);
}
