// code by jph
package ch.alpine.curios.map.cyc;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.List;

import ch.alpine.bridge.awt.AwtUtil;
import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.geo.GeoComponent;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.gfx.TextContour;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.curios.map.MapParam;
import ch.alpine.curios.map.geo.GeoPath;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.ArrayReshape;
import ch.alpine.tensor.alg.Drop;
import ch.alpine.tensor.ext.HomeDirectory;

@ReflectionMarker
class MapViewer implements ManipulateProvider {
  public final TileServers tileServers = TileServers.OpenStreetMap;
  public Boolean showCycles = false;
  public Boolean showGlobe = false;
  public Color marker = Color.BLUE;
  public String pathName = "glbe";
  public Boolean pathAdd = false;
  private final List<RouteRecord> segments = RouteDatabase.segments();
  public transient Fuse pathClear = Fuse.init();
  private GeoPath geoPath = new GeoPath();
  // ---
  final GeoComponent geoComponent = new GeoComponent() {
    @Override
    public void renderMore(Graphics2D graphics, ShowableConfig showableConfig) {
      RenderQuality.setQuality(graphics);
      RenderQuality.smoothLine(graphics, false);
      TextContour textContour = TextContour.of(graphics);
      Dimension dimension = getSize();
      final Point center = AwtUtil.center(dimension);
      if (showCycles) {
        Show show = new Show();
        show.showOptions.flags.clear();
        for (RouteRecord seg : segments) {
          Showable showable = show.add(ListLinePlot.of(seg.path()));
          showable.setStroke(new BasicStroke(4));
          showable.setColor(marker);
        }
        show.showRender(graphics, showableConfig);
      }
      if (showCycles) {
        graphics.setColor(marker);
        graphics.setColor(Color.BLUE);
        graphics.setStroke(new BasicStroke(4f));
        int n = geoPath.pathSeq.length() / 2;
        Tensor segDes = ArrayReshape.of(geoPath.pathSeq.stream().limit(n * 2), n, 2);
        {
          Show show = new Show();
          show.showOptions.flags.clear();
          for (Tensor seg : segDes) {
            Showable showable = show.add(ListLinePlot.of(seg));
            showable.setStroke(new BasicStroke(3));
            showable.setColor(new Color(0, 0, 255, 128));
          }
          show.showRender(graphics, showableConfig);
        }
      }
    };
  };
  private final ResourceLocator resourceLocator = ResourceLocator.of(MapViewer.class);
  private final Path properties = resourceLocator.properties(MapParam.class);
  private final Path path = HomeDirectory.Database.resolve("francetours.properties");
  private MapParam mapParam;

  public MapViewer() {
    mapParam = ObjectProperties.tryLoad(new MapParam(), properties);
    geoComponent.setTilePixel(mapParam.load());
    ObjectProperties.tryLoad(geoPath, path);
    LazyMouseListener lml = new LazyMouseListener() {
      @Override
      public void lazyClicked(MouseEvent mouseEvent) {
        TilePixel tilePixel = geoComponent.fromPoint(mouseEvent.getPoint());
        int button = mouseEvent.getButton();
        switch (button) {
        case 1:
          geoPath.pathSeq.append(tilePixel.lon_lat_center());
          geoComponent.repaint();
          break;
        // case 3:
        // int n = geoPath.pathSeq.length() / 2;
        // Tensor segDes = ArrayReshape.of(geoPath.pathSeq.stream().limit(n * 2), n, 2);
        // int index = 0;
        // for (Tensor seg : segDes) {
        // Point p1 = geoLayer.toPoint(seg.get(0));
        // Point p2 = geoLayer.toPoint(seg.get(1));
        // try {
        // Tensor v1 = Tensors.vector(p1.x, p1.y);
        // Tensor v2 = Tensors.vector(p2.x, p2.y);
        // Tensor dir = v2.subtract(v1);
        // Tensor nrm = Vector2Norm.NORMALIZE.apply(Cross.of(dir));
        // Tensor mat = Transpose.of(Tensors.of(dir, nrm));
        // Tensor sol = LinearSolve.of(mat, v1.negate());
        // if (Clips.unit().isInside(sol.Get(0)) && Clips.absolute(15).isInside(sol.Get(1))) {
        // IO.println("index=" + index);
        // IO.println(sol);
        // // IO.println();
        // geoPath.pathSeq = Flatten.of(Drop.index(segDes, index));
        // IO.println(geoPath.pathSeq);
        // geoComponent.repaint();
        // break;
        // }
        // } catch (Exception e) {
        // }
        // index += 1;
        // }
        }
      }
    };
    new LazyMouse(lml).addListenersTo(geoComponent);
  }

  @Override
  public Container getContainer() {
    geoComponent.tileServer = tileServers;
    // geoComponent.getCache().debug_print = debug_print;
    if (pathClear.getAndClear()) {
      if (Tensors.nonEmpty(geoPath.pathSeq))
        geoPath.pathSeq = Drop.TAIL.of(geoPath.pathSeq, 1);
    }
    return geoComponent;
  }

  @Override
  public void windowClosed() {
    ObjectProperties.trySave(geoPath, path);
    // FIXME This design is bad if multiple viewers are using the static queue!!!!
    geoComponent.tileServer.cache().clearQueue();
    mapParam.save(geoComponent.getTilePixel());
    ObjectProperties.trySave(mapParam, properties);
  }

  static void main() {
    new MapViewer().runStandalone();
  }
}
