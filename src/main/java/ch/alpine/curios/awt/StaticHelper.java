// code by jph
package ch.alpine.curios.awt;

import java.util.prefs.Preferences;

enum StaticHelper {
  ;
  /** per package only ! */
  static final Preferences PREFERENCES = Preferences.userNodeForPackage(StaticHelper.class);
}
