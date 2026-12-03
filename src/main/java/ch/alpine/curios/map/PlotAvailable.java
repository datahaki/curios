// code by jph
package ch.alpine.curios.map;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowComponent;
import ch.alpine.bridge.fig.plt.ImagePlot;
import ch.alpine.bridge.geo.MapImagesCache;
import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class PlotAvailable implements ManipulateProvider {
  private final ShowComponent showComponent = new ShowComponent();
  public Integer zpix = 4;
  public Integer delta = 4;

  @Override
  public Container getContainer() {
    MapImagesCache mapImagesCache = TileServers.OpenStreetMap.cache();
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
          boolean isAvailable = mapImagesCache.isAvailableOffline(tile);
          if (!isAvailable) {
            graphics.fillRect(x * wid, y * wid, wid, wid);
            ++counted;
          }
        }
      graphics.dispose();
    }
    Show show = new Show("missing: " + counted);
    show.add(ImagePlot.of(bufferedImage));
    showComponent.setShow(show);
    return showComponent;
  }

  static void main() {
    new PlotAvailable().runStandalone();
  }
}
