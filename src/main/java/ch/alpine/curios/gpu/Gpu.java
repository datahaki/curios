// code by jph
package ch.alpine.curios.gpu;

import ai.djl.Device;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import ai.djl.ndarray.types.Shape;

/** to eliminate warning:
 * VM arguments
 * --enable-native-access=ALL-UNNAMED */
public enum Gpu {
  INSTANCE;

  /** usually takes 8[s] */
  private Gpu() {
    // Default SLF4J SimpleLogger level for loggers without a specific prefix override.
    System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "info");
    // Raise ai.djl loggers to warn so startup INFO noise is suppressed while warnings remain visible.
    System.setProperty("org.slf4j.simpleLogger.log.ai.djl", "warn");
    System.setProperty("PYTORCH_VERSION", "2.7.1");
    System.setProperty("PYTORCH_FLAVOR", "cu128");
    try (NDManager manager = NDManager.newBaseManager(Device.gpu())) {
      NDArray probe = manager.ones(new Shape(4, 4)).matMul(manager.ones(new Shape(4, 4)));
      probe.toFloatArray();
    }
  }
}
