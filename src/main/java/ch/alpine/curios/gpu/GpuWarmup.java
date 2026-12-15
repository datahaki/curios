package ch.alpine.curios.gpu;

import ai.djl.Device;
import ai.djl.ndarray.NDManager;

public enum GpuWarmup {
  INSTANCE;

  private GpuWarmup() {
    System.setProperty("PYTORCH_VERSION", "2.7.1");
    System.setProperty("PYTORCH_FLAVOR", "cu128");
    try (NDManager manager = NDManager.newBaseManager(Device.gpu())) {
      IO.println(manager);
    }
  }
}
