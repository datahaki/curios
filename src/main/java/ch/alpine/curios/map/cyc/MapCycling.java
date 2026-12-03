// code by jph
package ch.alpine.curios.map.cyc;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JOptionPane;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowOption;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.Shows;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.StringPlot;
import ch.alpine.bridge.fig.plt.StringPlot.StringItem;
import ch.alpine.bridge.geo.GeoComponent;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.curios.map.MapParam;
import ch.alpine.curios.map.geo.GeoPath;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.ArrayReshape;
import ch.alpine.tensor.col.ColorDataIndexed;
import ch.alpine.tensor.col.ColorDataLists;
import ch.alpine.tensor.ext.HomeDirectory;
import ch.alpine.tensor.qty.DateTime;
import ch.alpine.tensor.red.Mean;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class MapCycling implements ManipulateProvider {
  private final TileServers tileServers = TileServers.OpenStreetMap;
  public Font font = new Font(Font.DIALOG, Font.BOLD, 12);
  public ColorDataLists cdl = ColorDataLists._097;
  public Color marker = Color.MAGENTA;
  public Color insert = Color.BLUE;
  public Integer width = 4;
  public EditMode editMode = EditMode.Candidates;
  public final RouteParam routeParam = new RouteParam();
  public transient Fuse append = Fuse.init();
  // ---
  private static final String[] LEGEND = { "2023", "2024", "2026" };
  private static final Scalar[] MARKS = { //
      DateTime.of(2023, Month.JULY, 1, 0, 0), //
      DateTime.of(2024, Month.JULY, 1, 0, 0), //
      DateTime.of(2025, Month.JULY, 1, 0, 0), //
      DateTime.of(2027, Month.JULY, 1, 0, 0), //
  };
  private final GeoComponent geoComponent = new GeoComponent() {
    @Override
    public void renderMore(Graphics2D graphics, ShowableConfig showableConfig) {
      RenderQuality.setQuality(graphics);
      RenderQuality.smoothLine(graphics, false);
      {
        ColorDataIndexed cdi = cdl.cyclic().deriveWithAlpha(128 + 64);
        Show show = new Show(cdi);
        show.showOptions.flags.clear();
        if (origin().tile().z() < 10) {
          for (int i = 0; i < LEGEND.length; ++i) {
            final int fi = i;
            Clip clip = Clips.interval(MARKS[i], MARKS[i + 1]);
            RouteDatabase.INSTANCE.routeRecords().stream() //
                .filter(seg -> clip.isInside(seg.localDate())) //
                .map(seg -> seg.path()) //
                .forEach(path -> {
                  Showable showable = show.add(ListLinePlot.of(path));
                  showable.setStroke(new BasicStroke(width));
                  showable.setColor(cdi.getColor(fi));
                });
          }
        } else {
          for (RouteRecord routeRecord : RouteDatabase.INSTANCE.routeRecords()) {
            Showable showable = show.add(ListLinePlot.of(routeRecord.path()));
            showable.setStroke(new BasicStroke(width));
            showable.setColor(marker);
          }
          DateTimeFormatter dtf = DateTimeFormatter.ofPattern("uuuu MMM dd");
          for (int i = 0; i < LEGEND.length; ++i) {
            Clip clip = Clips.interval(MARKS[i], MARKS[i + 1]);
            List<StringItem> list = RouteDatabase.INSTANCE.routeRecords().stream() //
                .filter(seg -> clip.isInside(seg.localDate())) //
                .map(seg -> StringItem.of( //
                    Mean.of(seg.path()), //
                    font, //
                    seg.dateString(dtf) + " \u219d " + seg.updn())) //
                .toList();
            Showable showable = show.add(StringPlot.of(list));
            showable.setLabel(LEGEND[i]);
          }
          show.showOptions.flags.set(ShowOption.LEGEND, true);
        }
        show.showRender(graphics, showableConfig);
      }
      if (EditMode.Finished.equals(editMode)) {
        Show show = Shows.undecorated(new Show());
        Showable showable = show.add(ListLinePlot.of(routeEntry.pathSeq));
        showable.setStroke(new BasicStroke(4f));
        showable.setColor(insert);
        show.add(ListPlot.of(routeEntry.pathSeq));
        show.showRender(graphics, showableConfig);
      }
      if (EditMode.Candidates.equals(editMode)) {
        graphics.setColor(marker);
        graphics.setColor(Color.BLUE);
        graphics.setStroke(new BasicStroke(4f));
        int n = candidates.pathSeq.length() / 2;
        Tensor segDes = ArrayReshape.of(candidates.pathSeq.stream().limit(n * 2), n, 2);
        Show show = new Show();
        show.showOptions.flags.clear();
        for (Tensor seg : segDes) {
          Showable showable = show.add(ListLinePlot.of(seg));
          showable.setStroke(new BasicStroke(3));
          showable.setColor(new Color(0, 0, 255, 128));
        }
        show.showRender(graphics, showableConfig);
      }
    };
  };
  private final ResourceLocator resourceLocator = ResourceLocator.of(MapCycling.class);
  // ---
  private final Path properties_mapParam = resourceLocator.properties(MapParam.class);
  private final MapParam mapParam = ObjectProperties.tryLoad(new MapParam(), properties_mapParam);
  private final Path path_routeEntry = resourceLocator.resolve("routedesign.properties");
  private final GeoPath routeEntry = new GeoPath();
  private final Path path_candidates = HomeDirectory.Database.resolve("francetours.properties");
  private final GeoPath candidates = new GeoPath();

  public MapCycling() {
    geoComponent.setTilePixel(mapParam.load());
    ObjectProperties.tryLoad(routeEntry, path_routeEntry);
    ObjectProperties.tryLoad(candidates, path_candidates);
    LazyMouseListener lml = new LazyMouseListener() {
      @Override
      public void lazyClicked(MouseEvent mouseEvent) {
        TilePixel tilePixel = geoComponent.fromPoint(mouseEvent.getPoint());
        int button = mouseEvent.getButton();
        switch (editMode) {
        case ViewOnly:
          break;
        case Finished:
          switch (button) {
          case MouseEvent.BUTTON1 -> routeEntry.pathSeq.append(tilePixel.lon_lat_center());
          case MouseEvent.BUTTON3 -> routeEntry.dropTail();
          }
          break;
        case Candidates:
          switch (button) {
          case MouseEvent.BUTTON1 -> candidates.pathSeq.append(tilePixel.lon_lat_center());
          case MouseEvent.BUTTON3 -> candidates.dropTail();
          }
          break;
        }
        geoComponent.repaint();
      }
    };
    new LazyMouse(lml).addListenersTo(geoComponent);
  }

  @Override
  public Container getContainer() {
    geoComponent.tileServer = tileServers;
    if (append.getAndClear() && EditMode.Finished.equals(editMode))
      if (1 < routeEntry.pathSeq.length()) {
        RouteDatabase.INSTANCE.append(routeParam, routeEntry.pathSeq);
        routeEntry.pathSeq = Tensors.empty();
      } else
        JOptionPane.showMessageDialog(geoComponent, "path too short");
    return geoComponent;
  }

  @Override
  public void windowClosed() {
    ObjectProperties.trySave(routeEntry, path_routeEntry);
    ObjectProperties.trySave(candidates, path_candidates);
    geoComponent.tileServer.cache().clearQueue();
    mapParam.save(geoComponent.getTilePixel());
    ObjectProperties.trySave(mapParam, properties_mapParam);
  }

  static void main() {
    new MapCycling().runStandalone();
  }
}
