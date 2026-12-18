// code by jph
package ch.alpine.curios.col;

import java.awt.image.BufferedImage;

import ch.alpine.extern.ResourceData;

enum ColorImage {
  ib,
  it,
  jm,
  jp,
  my,
  th;

  public BufferedImage load() {
    return ResourceData.bufferedImage("ch/alpine/curios/img/rgba_" + name() + ".jpg");
  }
}
