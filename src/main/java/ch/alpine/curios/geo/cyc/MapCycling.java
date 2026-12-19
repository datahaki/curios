// code by jph
package ch.alpine.curios.geo.cyc;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JOptionPane;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.awt.TextAlign;
import ch.alpine.bridge.awt.TextAlignPoint;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowOption;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.Shows;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.StringPlot;
import ch.alpine.bridge.fig.plt.StringPlot.StringItem;
import ch.alpine.bridge.geo.TileComponent;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.gfx.TextContour;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.math.SI;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldInitCollapsed;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.curios.geo.GeoPath;
import ch.alpine.curios.geo.MapParam;
import ch.alpine.extern.HomeDirectory;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.ArrayReshape;
import ch.alpine.tensor.col.ColorDataIndexed;
import ch.alpine.tensor.col.ColorDataLists;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.red.Mean;

@ReflectionMarker
class MapCycling implements ManipulateProvider {
  private final TileServers tileServers = TileServers.OpenStreetMap;
  public Font font = new Font(Font.DIALOG, Font.BOLD, 12);
  public ColorDataLists cdl = ColorDataLists._097;
  public Color marker = Color.MAGENTA;
  public Color insert = Color.BLUE;
  public Integer width = 4;
  public EditMode editMode = EditMode.Candidates;
  @FieldInitCollapsed
  public final RouteParam completed = new RouteParam();
  // ---
  private final TileComponent tileComponent = new TileComponent() {
    @Override
    protected void renderMore(Graphics2D graphics, ShowableConfig showableConfig) {
      RenderQuality.setQuality(graphics);
      RenderQuality.smoothLine(graphics, false);
      {
        ColorDataIndexed cdi = cdl.cyclic().deriveWithAlpha(128 + 64);
        Show show = Shows.undecorated(new Show(cdi));
        if (getTilePixel().tile().z() < 10) {
          for (Splits splits : Splits.values()) {
            RouteDatabase.INSTANCE.routeRecords().stream() //
                .filter(seg -> splits.clip.isInside(seg.localDate())) //
                .map(seg -> seg.path()) //
                .forEach(path -> {
                  Showable showable = show.add(ListLinePlot.of(path));
                  showable.setStroke(new BasicStroke(width));
                  showable.setColor(cdi.getColor(splits.ordinal()));
                });
          }
        } else {
          for (RouteRecord routeRecord : RouteDatabase.INSTANCE.routeRecords()) {
            Showable showable = show.add(ListLinePlot.of(routeRecord.path()));
            showable.setStroke(new BasicStroke(width));
            showable.setColor(marker);
          }
          DateTimeFormatter dtf = DateTimeFormatter.ofPattern("uuuu MMM dd");
          for (Splits splits : Splits.values()) {
            List<StringItem> list = RouteDatabase.INSTANCE.routeRecords().stream() //
                .filter(seg -> splits.clip.isInside(seg.localDate())) //
                .map(seg -> StringItem.of( //
                    Mean.of(seg.path()), //
                    font, //
                    seg.dateString(dtf) + " \u219d " + seg.updn())) //
                .toList();
            Showable showable = show.add(StringPlot.of(list));
            showable.setLabel(splits.legend);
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
        Scalar distance = SI.KILOMETERS.unitConvert(routeEntry.distance());
        TextContour textContour = TextContour.of(graphics);
        textContour.draw("" + distance.maps(DecimalForm._1), TileComponent.Z_INDENT_X, 100);
      }
      if (EditMode.Candidates.equals(editMode)) {
        graphics.setColor(marker);
        graphics.setColor(Color.BLUE);
        graphics.setStroke(new BasicStroke(4f));
        int n = candidates.pathSeq.length() / 2;
        Tensor segDes = ArrayReshape.of(candidates.pathSeq.stream().limit(n * 2), n, 2);
        Show show = Shows.undecorated(new Show());
        for (Tensor seg : segDes) {
          Showable showable = show.add(ListLinePlot.of(seg));
          showable.setStroke(new BasicStroke(3));
          showable.setColor(new Color(0, 0, 255, 128));
        }
        show.showRender(graphics, showableConfig);
      }
      // if (EditMode.ViewOnly.equals(editMode)) {
      // TilePixel tilePixel = getTilePixel();
      // Tensor tensor = GeoPosition.of(tilePixel.lon_lat_center());
      // graphics.setColor(Color.BLACK);
      // graphics.drawString("" + tensor.maps(Round._3), 0, 100);
      // }
    };

    @Override
    protected TextAlignPoint z_indicator() {
      return new TextAlignPoint(TextAlign.SOUTH, getSize().width / 2, 0);
    }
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
    tileComponent.setTilePixel(mapParam.load());
    ObjectProperties.tryLoad(routeEntry, path_routeEntry);
    ObjectProperties.tryLoad(candidates, path_candidates);
    LazyMouseListener lml = new LazyMouseListener() {
      @Override
      public void lazyClicked(MouseEvent mouseEvent) {
        TilePixel tilePixel = tileComponent.fromPoint(mouseEvent.getPoint());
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
        tileComponent.repaint();
      }
    };
    new LazyMouse(lml).attachTo(tileComponent);
  }

  @Override
  public Container getContainer() {
    tileComponent.tileServer = tileServers;
    if (completed.register.getAndClear() && EditMode.Finished.equals(editMode))
      if (1 < routeEntry.pathSeq.length()) {
        RouteDatabase.INSTANCE.append(completed, routeEntry.pathSeq);
        routeEntry.pathSeq = Tensors.empty();
      } else
        JOptionPane.showMessageDialog(tileComponent, "path too short");
    return tileComponent;
  }

  @Override
  public void windowClosed() {
    ObjectProperties.trySave(routeEntry, path_routeEntry);
    ObjectProperties.trySave(candidates, path_candidates);
    tileComponent.tileServer.tileImageCache().clearQueue();
    mapParam.save(tileComponent.getTilePixel());
    ObjectProperties.trySave(mapParam, properties_mapParam);
  }

  static void main() {
    new MapCycling().runStandalone();
  }
}
