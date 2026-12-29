// code by jph
package ch.alpine.curios.geo.wld;

import java.awt.Dimension;
import java.awt.image.BufferedImage;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.ShowOption;
import ch.alpine.bridge.fig.grd.AxisOption;
import ch.alpine.bridge.fig.plt.ImagePlot;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.math.Meshgrid;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Round;
import ch.alpine.tensor.sca.exp.Log;
import ch.alpine.tensor.sca.pow.Power;

@ReflectionMarker
class GlobeShow extends ShowManipulate {
  public TileServers tileServers = TileServers.OpenStreetMap;
  public Integer res = 100;
  @FieldSlider
  @FieldClip(min = "-3.14159265358979323846", max = "3.14159265358979323846")
  public Scalar lon_ofs = RealScalar.of(0);
  @FieldSlider
  @FieldClip(min = "-1.57", max = "1.57")
  public Scalar lat_ofs = RealScalar.of(0);
  @FieldSlider
  @FieldClip(min = "0", max = "1")
  public Scalar proxy = RealScalar.of(0);

  @Override
  protected Show getShow() {
    int z_max = tileServers.z_max();
    Scalar width = Power.of(2, proxy.multiply(RealScalar.of(-z_max)));
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of(Clips.absolute(width), Clips.absolute(width));
    Meshgrid meshgrid = Meshgrid.of(cbb, new Dimension(res, res));
    Scalar ofs = Log.base(2).apply(width.reciprocal());
    int tile_z = Round.intValueExact(Rational.of(res, 256).add(ofs));
    tile_z = Math.min(Math.max(0, tile_z), z_max);
    GlobePixel globePixel = new GlobePixel(tile_z, lon_ofs, lat_ofs);
    BufferedImage bufferedImage = meshgrid.image(globePixel::rgbaAt);
    Show show = new Show();
    show.showOptions.flags.set(ShowOption.FRAMED, false);
    show.showOptions.axisOptionsX.flags.set(AxisOption.GRID, false);
    show.showOptions.axisOptionsY.flags.set(AxisOption.GRID, false);
    ImagePlot imagePlot = ImagePlot.of(bufferedImage, cbb);
    show.add(imagePlot);
    return show;
  }

  static void main() {
    new GlobeShow().runStandalone();
  }
}
