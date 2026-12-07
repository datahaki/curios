// code by jph
package ch.alpine.curios.geo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ImagePlot;
import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TileImageCache;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class PlotAvailable extends ShowManipulate {
  public Integer zpix = 4;
  public Integer delta = 4;

  @Override
  public Show getShow() {
    TileImageCache tileImageCache = TileServers.OpenStreetMap.tileImageCache();
    long counted = 0;
    BufferedImage bufferedImage = WorldMapExport.world(zpix);
    {
      Graphics2D graphics = bufferedImage.createGraphics();
      graphics.setColor(new Color(255, 0, 0, 128));
      graphics.setStroke(new BasicStroke());
      final int zmax = zpix + delta;
      int wid = 256 >> delta;
      int max = Tile.maxInclusive(zmax);
      for (int x = 0; x <= max; ++x)
        for (int y = 0; y <= max; ++y) {
          Tile tile = new Tile(zmax, x, y);
          boolean isAvailable = tileImageCache.isAvailableOffline(tile);
          if (!isAvailable) {
            graphics.fillRect(x * wid, y * wid, wid, wid);
            ++counted;
          }
        }
      graphics.dispose();
    }
    Show show = new Show("missing: " + counted);
    show.add(ImagePlot.of(bufferedImage));
    return show;
  }

  static void main() {
    new PlotAvailable().runStandalone();
  }
}
