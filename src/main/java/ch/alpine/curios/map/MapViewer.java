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
        for (Tensor x : Subdivide.intermediate_increasing(Clips.absolute( Math.PI), DAYLINE_RES)) {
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
      // if (showGlobe && 4 < getTilePixel().tile().z()) {
      // ManifoldDisplay manifoldDisplay = S2Display.INSTANCE;
      // Tensor pvm = PvmBuilder.rot().setOffset(100, 100).setPerPixel(100).digest();
      // GeometricLayer geometricLayer = new GeometricLayer(pvm);
      // manifoldDisplay.background().render(geometricLayer, graphics);
      // {
      // TilePixel p00 = getTilePixel().shift(-center.x, -center.y);
      // TilePixel p10 = getTilePixel().shift(+center.x, -center.y);
      // TilePixel p11 = getTilePixel().shift(+center.x, +center.y);
      // TilePixel p01 = getTilePixel().shift(-center.x, +center.y);
      // List<TilePixel> list = List.of(p00, p10, p11, p01);
      // Tensor tensor = Tensor.of(list.stream().map(TilePixel::lon_lat).map(GeoPosition::of));
      // new PathRender(ColorStroke.CURVE, Slash.of(tensor, manifoldDisplay.point2xy()), true) //
      // .render(geometricLayer, graphics);
      // manifoldDisplay.showPoints(ColorPairs.CONTROL_POINTS, RealScalar.ONE, tensor) //
      // .render(geometricLayer, graphics);
      // }
      // final Scalar d_lat;
      // {
      // TilePixel pp0 = getTilePixel().shift(-center.x, 0);
      // TilePixel pm0 = getTilePixel().shift(+center.x, 0);
      // Tensor tensor = Tensor.of(Stream.of(pp0, pm0) //
      // .map(TilePixel::lon_lat).map(GeoPosition::xyz));
      // d_lat = Vector2Norm.between(tensor.get(0), tensor.get(1));
      // }
      // final Scalar d_lon;
      // {
      // TilePixel pp0 = getTilePixel().shift(0, -center.y);
      // TilePixel pm0 = getTilePixel().shift(0, +center.y);
      // Tensor tensor = Tensor.of(Stream.of(pp0, pm0) //
      // .map(TilePixel::lon_lat).map(GeoPosition::xyz));
      // d_lon = Vector2Norm.between(tensor.get(0), tensor.get(1));
      // }
      // textContour.draw("" + Tensors.of(d_lat, d_lon).maps(Round._2), 0, dimension.height - 40);
      // }
      if (8 <= getTilePixel().tile().z()) {
        // graphics.setStroke(new BasicStroke(2f));
        // Path2D path2d = geoLayer.toPath2D(geoPath.pathSeq);
        // graphics.setColor(Color.RED);
        // graphics.draw(path2d);
        // textContour.draw("" + geoPath.distance().maps(Round.FUNCTION), 0, 50);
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
          {
            gfx.setColor(Color.BLACK);
            gfx.setStroke(new BasicStroke(1));
            Optional<TilePixel> zoomIncr = origin().widIncr(-minizoom * 256, tileServer.z_max());
            if (zoomIncr.isPresent()) {
              TilePixel zoom = zoomIncr.orElseThrow();
              Point point = zoom.offsetTo(submap.getTilePixel());
              gfx.drawRect(minilen / 2 - point.x, minilen / 2 - point.y, 2 * point.x, 2 * point.y);
            }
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
  }

  @Override
  public Container getContainer() {
    geoComponent.tileServer = tileServers;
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
