// code by jph
package ch.alpine.curios.img;

import java.awt.Container;
import java.io.File;
import java.io.IOException;

import javax.swing.JTextArea;

import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldExistingDirectory;
import ch.alpine.bridge.ref.ann.FieldLabel;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.ext.HomeDirectory;

@ReflectionMarker
class ImageGalleryDemo implements ManipulateProvider {
  private final JTextArea jTextArea = new JTextArea();
  @FieldLabel("source directory")
  @FieldExistingDirectory
  public File src = HomeDirectory.Pictures.resolve("").toFile();
  @FieldLabel("destination directory")
  public File dst = HomeDirectory.public_html.resolve("photos", "2025_barberini").toFile();
  public transient Fuse fuse = Fuse.init();

  @Override
  public Container getContainer() {
    if (fuse.getAndClear()) {
      // TODO confirm dialog if index.html already exists
      try {
        ImageGallery.of(src.toPath(), dst.toPath());
      } catch (IOException e) {
        e.printStackTrace();
      }
      jTextArea.setText("here");
    }
    return jTextArea;
  }

  static void main() {
    new ImageGalleryDemo().runStandalone();
  }
}
