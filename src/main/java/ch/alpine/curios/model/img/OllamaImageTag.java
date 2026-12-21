// code by jph, gemini
package ch.alpine.curios.model.img;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.curios.model.OllamaLocal;
import ch.alpine.curios.model.OptModel;
import ch.alpine.extern.HomeDirectory;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.img.ImageResize;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.qty.Timing;
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.response.OllamaResult;

class OllamaImageTag implements ManipulateProvider {
  public final OptModel optModel = new OptModel();
  public Path root = HomeDirectory.Pictures.resolve("");
  @FieldSelectionCallback("browse")
  public String name = "";
  private final JPanel jPanel = new JPanel(new BorderLayout());
  private final JLabel jLabel = new JLabel();
  private final JTextArea jTextArea = new JTextArea();
  private final JScrollPane jScrollPane = new JScrollPane(jTextArea);

  public List<String> browse() {
    try {
      return Files.list(root).filter(p -> !Files.isDirectory(p)) //
          .map(Path::getFileName) //
          .map(Object::toString) //
          .sorted().toList();
    } catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return List.of();
  }

  public OllamaImageTag() {
    jTextArea.setLineWrap(true);
    jTextArea.setWrapStyleWord(true);
    jTextArea.setEditable(false);
    jPanel.add(jLabel, BorderLayout.NORTH);
    jPanel.add(jScrollPane, BorderLayout.CENTER);
  }

  @Override
  public Container getContainer() {
    Path path = root.resolve(name);
    if (Files.isRegularFile(path))
      try {
        File file = path.toFile();
        {
          BufferedImage bufferedImage = ImageIO.read(file);
          bufferedImage = ImageResize.DEGREE_3.of(bufferedImage, RealScalar.TWO);
          jLabel.setIcon(new ImageIcon(bufferedImage));
        }
        OllamaGenerateRequest request = optModel.generateRequest() //
            .withPrompt("Describe this image in detail.") //
            .withImages(List.of(file)) //
            .build();
        Timing timing = Timing.started();
        System.out.print("starting... ");
        OllamaResult result = OllamaLocal.INSTANCE.ollama().generate(request, null);
        IO.println(timing.seconds().maps(DecimalForm._1));
        jTextArea.setText(result.getResponse());
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    return jPanel;
  }

  static void main() {
    new OllamaImageTag().runStandalone();
  }
}
