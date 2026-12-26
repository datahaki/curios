// code by jph
package ch.alpine.curios.puzzle.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Objects;

import org.junit.jupiter.api.Test;

import ch.alpine.curios.puzzle.UbongoPublish;

class StaticHelperTest {
  @Test
  void test() {
    BufferedImage bufferedImage = new BufferedImage(1000, 1000, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = bufferedImage.createGraphics();
    StaticHelper.draw(graphics, UbongoPublish.AIRPLAN1, 46);
    graphics.dispose();
  }

  @Test
  void testResData21() {
    StaticHelper.DICE.stream().forEach(Objects::requireNonNull);
    for (BufferedImage bufferedImage : StaticHelper.DICE) {
      Objects.requireNonNull(bufferedImage);
      assertEquals(294, bufferedImage.getWidth());
      assertEquals(294, bufferedImage.getHeight());
    }
  }
}
