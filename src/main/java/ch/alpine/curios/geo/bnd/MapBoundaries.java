// code by jph
package ch.alpine.curios.geo.bnd;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.Objects;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.Shows;
import ch.alpine.bridge.fig.plt.PolygonPlot;
import ch.alpine.bridge.geo.TileComponent;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.math.SI;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.curios.geo.GeoBoundaries;
import ch.alpine.curios.geo.MapParam;
import ch.alpine.curios.geo.reg.RegionTiles;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.api.ScalarUnaryOperator;

/** For Java, I recommend an architecture based on
 * ExecutorService + BlockingQueue (or CompletableFuture) +
 * a thread-safe tile cache, with all GUI updates
 * dispatched to the GUI's event thread. */
@ReflectionMarker
class MapBoundaries implements ManipulateProvider {
  public final TileServers tileServers = TileServers.OpenStreetMap;
  public final BoundariesParam boundariesParam = new BoundariesParam();
  public Boolean download = true;
  public Integer depth = 6;
  public transient Fuse load = Fuse.init();
  // ---
  private final TileComponent tileComponent = new TileComponent() {
    @Override
    public void renderMore(Graphics2D graphics, ShowableConfig showableConfig) {
      RenderQuality.setQuality(graphics);
      {
        Tensor paths = GeoBoundaries.INSTANCE.cache_apply(boundariesParam.country);
        if (Objects.nonNull(paths)) {
          Show show = Shows.undecorated(new Show());
          show.showOptions.flags.clear();
          for (Tensor path : paths) {
            Showable showable = show.add(PolygonPlot.of(path));
            showable.setStroke(new BasicStroke(3));
            showable.setColor(new Color(255, 0, 0, 128 + 64));
          }
          show.showRender(graphics, showableConfig);
        }
      }
      if (load.getAndClear()) {
        new Thread(() -> {
          Tensor all = GeoBoundaries.INSTANCE.cache_apply(boundariesParam.country);
          if (Objects.nonNull(all)) {
            RegionTiles regionTiles = new RegionTiles(all, depth);
            ShowGridComponent.asJFrame(regionTiles.shows());
            if (download)
              regionTiles.stream().forEach(tileComponent.tileServer.tileImageCache()::getTile);
          }
        }).start();
      }
    };
  };
  private final ResourceLocator resourceLocator = ResourceLocator.of(getClass());
  private final Path properties = resourceLocator.properties(MapParam.class);
  private final MapParam mapParam = ObjectProperties.tryLoad(new MapParam(), properties);

  public MapBoundaries() {
    tileComponent.setTilePixel(mapParam.load());
    LazyMouseListener lml = new LazyMouseListener() {
      @Override
      public void lazyClicked(MouseEvent mouseEvent) {
        int button = mouseEvent.getButton();
        switch (button) {
        case 1:
          TilePixel tilePixel = tileComponent.fromPoint(mouseEvent.getPoint());
          Tensor lon_lat = tilePixel.lon_lat_center();
          GeometryFactory gf = new GeometryFactory();
          ScalarUnaryOperator suo = SI.DEGREES.quantityMagnitude();
          Coordinate cd = new Coordinate( //
              suo.apply(lon_lat.Get(0)).number().doubleValue(), //
              suo.apply(lon_lat.Get(1)).number().doubleValue());
          Point point = gf.createPoint(cd);
          boundariesParam.country = GeoBoundaries.INSTANCE.inside(point);
          tileComponent.repaint();
          break;
        }
      }
    };
    new LazyMouse(lml).attachTo(tileComponent);
  }

  @Override
  public Container getContainer() {
    tileComponent.tileServer = tileServers;
    return tileComponent;
  }

  @Override
  public void windowClosed() {
    tileComponent.tileServer.tileImageCache().clearQueue();
    mapParam.save(tileComponent.getTilePixel());
    ObjectProperties.trySave(mapParam, properties);
  }

  static void main() {
    new MapBoundaries().runStandalone();
  }
}
