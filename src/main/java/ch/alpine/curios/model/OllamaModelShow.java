// code by jph
package ch.alpine.curios.model;

import java.awt.Container;
import java.util.Optional;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import ch.alpine.bridge.pro.ManipulateProvider;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.response.Model;
import io.github.ollama4j.models.response.ModelDetail;

/** {@link OllamaLocal#models()} */
class OllamaModelShow implements ManipulateProvider {
  public final OptModel optModel = new OptModel();
  private final JTextArea jTextArea = new JTextArea();
  private final JScrollPane jScrollPane = new JScrollPane(jTextArea);

  OllamaModelShow() {
    jTextArea.setLineWrap(true);
    jTextArea.setWrapStyleWord(true);
    jTextArea.setEditable(false);
  }

  @Override
  public Container getContainer() {
    Optional<Model> optional = OllamaLocal.models() //
        .filter(m -> m.getModelName().equals(optModel.name)).findFirst();
    if (optional.isPresent()) {
      StringBuilder stringBuilder = new StringBuilder();
      Model model = optional.orElseThrow();
      stringBuilder.append(model);
      try {
        ModelDetail modelDetail = OllamaLocal.INSTANCE.ollama().getModelDetails(optModel.name);
        stringBuilder.append(modelDetail);
      } catch (OllamaException e) {
        System.err.println("detail not found: " + optModel.name);
      }
      jTextArea.setText(stringBuilder.toString());
      jTextArea.setCaretPosition(0);
    } else
      jTextArea.setText("");
    return jScrollPane;
  }

  static void main() {
    new OllamaModelShow().runStandalone();
  }
}
