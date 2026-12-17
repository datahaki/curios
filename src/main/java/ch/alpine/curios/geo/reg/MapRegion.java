// code by jph
package ch.alpine.curios.geo.reg;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.nio.file.Path;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowGridComponent;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.Shows;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.PolygonPlot;
import ch.alpine.bridge.geo.TileComponent;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.io.TensorToJavaArray;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.curios.geo.GeoPath;
import ch.alpine.curios.geo.MapParam;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Drop;
import ch.alpine.tensor.sca.Round;

/** For Java, I recommend an architecture based on
 * ExecutorService + BlockingQueue (or CompletableFuture) +
 * a thread-safe tile cache, with all GUI updates
 * dispatched to the GUI's event thread. */
@ReflectionMarker
class MapRegion implements ManipulateProvider {
  public final TileServers tileServers = TileServers.OpenStreetMap;
  public transient Fuse pathClear = Fuse.init();
  public Integer depth = 13;
  public Boolean download = false;
  public transient Fuse load = Fuse.init();
  public String name = "name";
  public transient Fuse print = Fuse.init();
  // ---
  private final TileComponent tileComponent = new TileComponent() {
    @Override
    protected void renderMore(Graphics2D graphics, ShowableConfig showableConfig) {
      Show show = Shows.undecorated(new Show());
      show.showOptions.flags.clear();
      {
        Showable showable = show.add(PolygonPlot.of(geoPath.pathSeq, PlotOption.FILL));
        showable.setStroke(new BasicStroke(4f));
        showable.setColor(new Color(255, 0, 0, 32));
      }
      {
        show.add(ListPlot.of(geoPath.pathSeq));
      }
      show.showRender(graphics, showableConfig);
    };
  };
  private final GeoPath geoPath = new GeoPath();
  private final ResourceLocator resourceLocator = ResourceLocator.of(MapRegion.class);
  private final Path properties = resourceLocator.properties(MapParam.class);
  private final Path path = resourceLocator.resolve("region2.properties");
  private final MapParam mapParam = ObjectProperties.tryLoad(new MapParam(), properties);

  public MapRegion() {
    tileComponent.setTilePixel(mapParam.load());
    ObjectProperties.tryLoad(geoPath, path);
    LazyMouseListener lml = new LazyMouseListener() {
      @Override
      public void lazyClicked(MouseEvent mouseEvent) {
        int button = mouseEvent.getButton();
        switch (button) {
        case 1:
          TilePixel tilePixel = tileComponent.fromPoint(mouseEvent.getPoint());
          geoPath.pathSeq.append(tilePixel.lon_lat_center());
          tileComponent.repaint();
          break;
        case 3:
          if (0 < geoPath.pathSeq.length()) {
            geoPath.pathSeq = Drop.TAIL.of(geoPath.pathSeq, 1);
            tileComponent.repaint();
          }
          break;
        }
      }
    };
    new LazyMouse(lml).attachTo(tileComponent);
  }

  @Override
  public Container getContainer() {
    tileComponent.tileServer = tileServers;
    if (pathClear.getAndClear()) {
      geoPath.pathSeq = Tensors.empty();
    }
    if (load.getAndClear()) {
      new Thread(() -> {
        Tensor all = Tensors.of(geoPath.pathSeq);
        RegionTiles regionTiles = new RegionTiles(all, depth);
        ShowGridComponent.asJFrame(regionTiles.shows());
        if (download)
          regionTiles.stream().forEach(tileComponent.tileServer.tileImageCache()::getTile);
      }).start();
    }
    if (print.getAndClear()) {
      TensorToJavaArray.matrix(name.toUpperCase(), geoPath.pathSeq.maps(Round._7)) //
          .forEach(IO::println);
    }
    return tileComponent;
  }

  @Override
  public void windowClosed() {
    ObjectProperties.trySave(geoPath, path);
    tileComponent.tileServer.tileImageCache().clearQueue();
    mapParam.save(tileComponent.getTilePixel());
    ObjectProperties.trySave(mapParam, properties);
  }

  static void main() {
    new MapRegion().runStandalone();
  }
}
