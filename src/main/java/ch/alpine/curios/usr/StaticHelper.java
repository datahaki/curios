// code by jph
package ch.alpine.curios.usr;

enum StaticHelper {
  ;
  static void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
