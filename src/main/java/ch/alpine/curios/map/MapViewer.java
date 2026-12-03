// code by jph
package ch.alpine.curios.map;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.geo.GeoComponent;
import ch.alpine.bridge.geo.Sunpoint;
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
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class MapViewer implements ManipulateProvider {
  private static final int DAYLINE_RES = 100;
  public TileServers tileServers = TileServers.OpenStreetMap;
  @FieldSlider
  @FieldClip(min = "0", max = "5")
  public Integer minizoom = 3;
  @FieldSelectionArray({ "128", "256", "384", "512" })
  public Integer minilen = 256;
  public Boolean axis_x = true;
  public Boolean axis_y = true;
  public Boolean twilight_zone = true;
  public LocalDateTime utc = LocalDateTime.now(ZoneOffset.UTC).withNano(0);
  public Boolean now = true;
  // ---
  final GeoComponent geoComponent = new GeoComponent() {
    @Override
    public void renderMore(Graphics2D graphics, ShowableConfig showableConfig) {
      RenderQuality.setQuality(graphics);
      RenderQuality.smoothLine(graphics, false);
      Dimension dimension = getSize();
      if (twilight_zone) {
        Sunpoint sunpoint = now ? Sunpoint.now() : Sunpoint.of(utc);
        Tensor list = Tensors.empty();
        for (Tensor x : Subdivide.intermediate_increasing(Clips.absolute(Math.PI), DAYLINE_RES)) {
          Scalar lat = sunpoint.fromLongitude((Scalar) x);
          if (TilePixel.LAT_DOMAIN.isInside(lat))
            list.append(Tensors.of(x, lat));
        }
        Show show = new Show();
        show.showOptions.flags.clear();
        Showable showable = show.add(ListLinePlot.of(list));
        showable.setColor(new Color(0, 128, 128, 128));
        try {
          show.showRender(graphics, showableConfig);
        } catch (Exception e) {
          e.printStackTrace();
        }
      }
      if (4 < getTilePixel().tile().z() && minizoom != 0) {
        int inset = 50;
        GeoComponent submap = new GeoComponent();
        Optional<TilePixel> optional = getTilePixel().widIncr(-minizoom * 256, tileServer.z_max());
        if (optional.isPresent()) {
          submap.setTilePixel(optional.orElseThrow());
          submap.tileServer = geoComponent.tileServer;
          submap.setSize(new Dimension(minilen, minilen));
          graphics.setColor(Color.RED);
          Graphics2D gfx = (Graphics2D) graphics.create(dimension.width - minilen - inset, 0, minilen, minilen);
          Shape shape = new Ellipse2D.Double(0, 0, minilen, minilen);
          gfx.setClip(shape);
          submap.printAll(gfx);
          gfx.setColor(Color.RED);
          gfx.setStroke(new BasicStroke(3f));
          gfx.draw(shape);
          Optional<TilePixel> zoomIncr = origin().widIncr(-minizoom * 256, tileServer.z_max());
          if (zoomIncr.isPresent()) {
            TilePixel zoom = zoomIncr.orElseThrow();
            Point point = zoom.offsetTo(submap.getTilePixel());
            gfx.setColor(new Color(0, 0, 0, 128));
            gfx.setStroke(new BasicStroke(1));
            // TODO wrong
            gfx.drawRect(minilen / 2 - point.x, minilen / 2 - point.y, 2 * point.x, 2 * point.y);
          }
          gfx.dispose();
        }
      }
    };
  };
  final ResourceLocator resourceLocator = ResourceLocator.of(MapViewer.class);
  Path properties = resourceLocator.properties(MapParam.class);
  MapParam mapParam;

  public MapViewer() {
    mapParam = ObjectProperties.tryLoad(new MapParam(), properties);
    geoComponent.setTilePixel(mapParam.load());
    geoComponent.axis_x = false;
    geoComponent.axis_y = false;
  }

  @Override
  public Container getContainer() {
    geoComponent.tileServer = tileServers;
    geoComponent.axis_x = axis_x;
    geoComponent.axis_y = axis_y;
    return geoComponent;
  }

  @Override
  public void windowClosed() {
    // FIXME This design is bad if multiple viewers are using the static queue!!!!
    geoComponent.tileServer.cache().clearQueue();
    mapParam.save(geoComponent.getTilePixel());
    ObjectProperties.trySave(mapParam, properties);
  }

  static void main() {
    new MapViewer().runStandalone();
  }
}
