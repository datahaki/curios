// code by jph
package ch.alpine.curios.geo;

import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

import javax.imageio.ImageIO;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TileImage;
import ch.alpine.bridge.geo.TileImageCache;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.ext.HomeDirectory;

@ReflectionMarker
class WorldMapExport implements ManipulateProvider {
  /** the java lib does not like images with width and height of 65536 */
  @FieldClip(min = "0", max = "7")
  public Integer z = 3;
  public transient Fuse export = Fuse.init();

  static BufferedImage world(int z) {
    int wid = 1 << (z + 8);
    BufferedImage bufferedImage = new BufferedImage(wid, wid, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = bufferedImage.createGraphics();
    TileImageCache tileImageCache = TileServers.OpenStreetMap.tileImageCache();
    int max = Tile.maxExclusive(z);
    for (int x = 0; x < max; ++x)
      for (int y = 0; y < max; ++y) {
        Tile tile = new Tile(z, x, y);
        TileImage tileImage = tileImageCache.getTile(tile);
        if (Objects.nonNull(tileImage)) {
          BufferedImage image = tileImage.bufferedImage();
          graphics.drawImage(image, x << 8, y << 8, null);
        }
      }
    graphics.dispose();
    return bufferedImage;
  }

  @Override
  public Container getContainer() {
    if (export.getAndClear()) {
      BufferedImage bufferedImage = world(z);
      Path path = HomeDirectory.Pictures.resolve("world" + z + ".png");
      try {
        ImageIO.write(bufferedImage, "png", path.toFile());
        JOptionPane.showMessageDialog(null, path.toString());
      } catch (IOException e) {
        e.printStackTrace();
      }
    }
    int wid = 1 << (z + 8);
    return new JLabel(wid + " x " + wid, SwingConstants.CENTER);
  }

  static void main() {
    new WorldMapExport().runStandalone();
  }
}
