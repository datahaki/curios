// code by jph
package ch.alpine.curios.geo;

import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.NavigableMap;
import java.util.NavigableSet;

import javax.swing.ImageIcon;
import javax.swing.JLabel;

import ch.alpine.bridge.awt.AwtUtil;
import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TileImage;
import ch.alpine.bridge.geo.TileImageCache;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.gfx.TextContour;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;

@ReflectionMarker
class LargeTileView implements ManipulateProvider {
  /** the java lib does not like images with width and height of 65536 */
  @FieldClip(min = "0", max = "19")
  public Integer z = 3;
  public Integer index = 0;
  public transient Fuse export = Fuse.init();
  NavigableMap<Long, List<Tile>> navigableMap = null;

  @Override
  public Container getContainer() {
    NavigableMap<Long, List<Tile>> navigableMap = StaticHelper.CACHE.apply(z).navigableMap();
    NavigableSet<Long> navigableSet = navigableMap.descendingKeySet();
    int count = 0;
    for (Long key : navigableSet)
      for (Tile tile : navigableMap.get(key)) {
        if (count == index) {
          TileImageCache tileImageCache = TileServers.OpenStreetMap.tileImageCache();
          Path path = tileImageCache.path(tile);
          TileImage tileImage = tileImageCache.getTile(tile);
          BufferedImage bufferedImage = tileImage.bufferedImage();
          Graphics2D graphics2d = bufferedImage.createGraphics();
          RenderQuality.setQuality(graphics2d);
          {
            try {
              // Get the basic file attributes
              BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class);
              // Get the creation time
              Instant instant = attributes.creationTime().toInstant();
              // Convert Instant to LocalDateTime
              LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
              // Print the creation time as LocalDateTime
              TextContour textContour = TextContour.of(graphics2d);
              textContour.draw("" + localDateTime, 0, 14);
              textContour.draw("" + key, 0, 28);
            } catch (IOException e) {
              e.printStackTrace();
            }
          }
          graphics2d.dispose();
          ImageIcon imageIcon = new ImageIcon(bufferedImage);
          return AwtUtil.iconAsLabel(imageIcon);
        }
        ++count;
      }
    return new JLabel("not found");
  }

  static void main() {
    new LargeTileView().runStandalone();
  }
}
