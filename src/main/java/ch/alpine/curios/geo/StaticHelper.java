// code by jph
package ch.alpine.curios.geo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

import ch.alpine.bridge.geo.Tile;
import ch.alpine.bridge.geo.TileImageCache;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.extern.Cache;

enum StaticHelper {
  ;
  public record NMapLlt(NavigableMap<Long, List<Tile>> navigableMap) {
  }

  public static final Cache<Integer, NMapLlt> CACHE = Cache.of(StaticHelper::world, 4);

  private static NMapLlt world(int z) {
    TileImageCache tileImageCache = TileServers.OpenStreetMap.tileImageCache();
    NavigableMap<Long, List<Tile>> navigableMap = new TreeMap<>();
    int max = Tile.maxExclusive(z);
    for (int x = 0; x < max; ++x)
      for (int y = 0; y < max; ++y) {
        Tile tile = new Tile(z, x, y);
        tileImageCache.isAvailableOffline(tile);
        Path path = tileImageCache.path(tile);
        if (Files.isRegularFile(path))
          try {
            navigableMap.computeIfAbsent(Files.size(path), _ -> new ArrayList<>(z)).add(tile);
          } catch (IOException e) {
            e.printStackTrace();
          }
      }
    IO.println(z + " -> " + navigableMap.size());
    return new NMapLlt(navigableMap);
  }
}
