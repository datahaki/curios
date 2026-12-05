// code by jph
package ch.alpine.curios.usr;

import java.util.prefs.Preferences;

enum StaticHelper {
  ;
  static void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  /** per package only ! */
  static final Preferences PREFERENCES = Preferences.userNodeForPackage(StaticHelper.class);
}
