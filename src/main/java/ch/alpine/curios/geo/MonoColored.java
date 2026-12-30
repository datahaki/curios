// code by jph
package ch.alpine.curios.geo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import ch.alpine.bridge.geo.TileServers;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.qty.Timing;

/** 4810649 */
class MonoColored {
  public final boolean DELETE_MONOCHROMATIC = false;
  // ---
  public TileServers tileServers = TileServers.OpenStreetMap;
  private long count = 0;
  private long count_monochromatic = 0;

  private void recur(Path dir) throws IOException {
    for (Path path : Files.list(dir).toList())
      if (Files.isDirectory(path))
        recur(path);
      else {
        handleFile(path);
        ++count;
      }
  }

  private void handleFile(Path path) throws IOException {
    long size = Files.size(path);
    if (size < 120) {
      if (DELETE_MONOCHROMATIC) {
        boolean deleteIfExists = Files.deleteIfExists(path);
        if (deleteIfExists)
          IO.println(path);
      }
      ++count_monochromatic;
    }
  }

  public void runStandalone() {
    Timing timing = Timing.started();
    try {
      count = 0;
      recur(tileServers.path());
    } catch (IOException e) {
      e.printStackTrace();
    }
    IO.println(timing.seconds().maps(DecimalForm._1));
    IO.println("count=" + count);
    IO.println("count_monochromatic=" + count_monochromatic);
  }

  static void main() {
    new MonoColored().runStandalone();
  }
}
