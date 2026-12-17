// code by jph
package ch.alpine.curios.geo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.fig.PlotOption;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.Shows;
import ch.alpine.bridge.fig.plt.PolygonPlot;
import ch.alpine.bridge.fig.plt.StringPlot;
import ch.alpine.bridge.fig.plt.StringPlot.StringItem;
import ch.alpine.bridge.geo.Sunpoint;
import ch.alpine.bridge.geo.TileComponent;
import ch.alpine.bridge.geo.TileImageCache;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSelectionArray;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Sign;

@ReflectionMarker
class MapViewer implements ManipulateProvider {
  public final TileServers tileServers = TileServers.OpenStreetMap;
  @FieldSlider
  @FieldClip(min = "0", max = "5")
  public Integer minizoom = 3;
  @FieldSelectionArray({ "128", "256", "384", "512" })
  public Integer minilen = 256;
  public Boolean axis_x = true;
  public Boolean axis_y = true;
  public final Twilight twilight = new Twilight();
  // ---
  private final TileComponent tileComponent = new TileComponent() {
    @Override
    protected void renderMore(Graphics2D graphics, ShowableConfig showableConfig) {
      RenderQuality.setQuality(graphics);
      RenderQuality.smoothLine(graphics, false);
      Dimension dimension = getSize();
      if (twilight.display) {
        Sunpoint sunpoint = twilight.sunpoint();
        int res = showableConfig.rectangle().width / 10 + 1;
        Tensor list = Tensors.reserve(res + 5);
        CoordinateBoundingBox cbb = showableConfig.cbb();
        Clip lon_clip = cbb.clip(0);
        Scalar sun_lat = Sign.isPositiveOrZero(sunpoint.lat()) //
            ? cbb.clip(1).min()
            : cbb.clip(1).max();
        list.append(Tensors.of(lon_clip.min(), sun_lat));
        for (Tensor _x : Subdivide.increasing(lon_clip, res)) {
          Scalar lon = (Scalar) _x;
          Scalar lat = sunpoint.fromLongitude(lon);
          list.append(Tensors.of(lon, TilePixel.LAT_DOMAIN.apply(lat)));
        }
        list.append(Tensors.of(lon_clip.max(), sun_lat));
        Show show = Shows.undecorated(new Show());
        Showable showable = show.add(PolygonPlot.of(list, PlotOption.FILL));
        showable.setColor(new Color(0, 128, 128, 32));
        show.add(StringPlot.of(List.of(StringItem.of(sunpoint.lon_lat(), "\u26ed"))));
        show.showRender(graphics, showableConfig);
      }
      if (4 < getTilePixel().tile().z() && minizoom != 0) {
        int inset = 50;
        int diamet = Math.min(minilen, dimension.width - inset);
        if (5 < diamet) {
          Optional<TilePixel> optional = getTilePixel().widIncr(-minizoom * 256, tileServer.z_max());
          if (optional.isPresent()) {
            TilePixel minitile = optional.orElseThrow();
            Graphics2D gfx = (Graphics2D) graphics.create(dimension.width - diamet - inset, 0, diamet, diamet);
            {
              final Shape shape = new Ellipse2D.Double(0, 0, diamet, diamet);
              Shape oldClip = gfx.getClip();
              gfx.clip(shape); // intersection
              minimap.setTilePixel(minitile);
              minimap.tileServer = tileComponent.tileServer;
              minimap.setSize(new Dimension(diamet, diamet));
              minimap.printAll(gfx); // causes enforeBounds!
              // minitile = minimap.getTilePixel();
              // TODO the math here is probably overly complicated
              Optional<TilePixel> zoomIncr = fromPoint(new Point(0, 0)).widIncr(-minizoom * 256, tileServer.z_max());
              if (zoomIncr.isPresent()) {
                TilePixel zoom = zoomIncr.orElseThrow();
                Point point = zoom.offsetTo(minitile);
                gfx.setColor(new Color(0, 0, 0, 128));
                gfx.setStroke(new BasicStroke());
                // TODO wrong
                gfx.drawRect(diamet / 2 - point.x, diamet / 2 - point.y, 2 * point.x, 2 * point.y);
              }
              gfx.setClip(oldClip);
              RenderQuality.setQuality(gfx);
              gfx.setColor(new Color(128, 128, 128, 128));
              gfx.setStroke(new BasicStroke(3f));
              gfx.draw(shape);
            }
            gfx.dispose();
          }
        }
      }
    };
  };
  private final TileComponent minimap = new TileComponent();
  private final ResourceLocator resourceLocator = ResourceLocator.of(MapViewer.class);
  private final Path properties = resourceLocator.properties(MapParam.class);
  private final MapParam mapParam;

  public MapViewer() {
    mapParam = ObjectProperties.tryLoad(new MapParam(), properties);
    tileComponent.setTilePixel(mapParam.load());
    tileComponent.axis_x = false;
    tileComponent.axis_y = false;
    LazyMouse lazyMouse = new LazyMouse(new LazyMouseListener() {
      @Override
      public void lazyClicked(MouseEvent mouseEvent) {
        TilePixel tilePixel = tileComponent.fromPoint(mouseEvent.getPoint());
        final int z_now = tilePixel.tile().z();
        Tensor lon_lat_center = tilePixel.lon_lat_center();
        TileImageCache tileImageCache = tileServers.tileImageCache();
        int z_goal = z_now + 1;
        int z_max = z_goal + 4;
        for (int z = z_goal; z < z_max; ++z) {
          Optional<TilePixel> optional = TilePixel.from(z, 256, lon_lat_center);
          if (optional.isPresent()) {
            boolean availableOffline = tileImageCache.isAvailableOffline(optional.orElseThrow().tile());
            if (!availableOffline)
              break;
            z_goal = z;
          } else
            break;
        }
        tileComponent.setZoomAtMouse(z_goal);
      }
    });
    lazyMouse.attachTo(tileComponent);
  }

  @Override
  public Container getContainer() {
    tileComponent.tileServer = tileServers;
    tileComponent.axis_x = axis_x;
    tileComponent.axis_y = axis_y;
    return tileComponent;
  }

  @Override
  public void windowClosed() {
    // FIXME This design is bad if multiple viewers are using the static queue!!!!
    tileComponent.tileServer.tileImageCache().clearQueue();
    mapParam.save(tileComponent.getTilePixel());
    ObjectProperties.trySave(mapParam, properties);
  }

  static void main() {
    new MapViewer().runStandalone();
  }
}
