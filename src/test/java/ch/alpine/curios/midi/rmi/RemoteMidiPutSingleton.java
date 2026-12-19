// code by jph
package ch.alpine.curios.midi.rmi;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/** Careful: do not invoke twice on same pc */
public enum RemoteMidiPutSingleton {
  INSTANCE;

  private final Registry registry;

  RemoteMidiPutSingleton() {
    try {
      registry = LocateRegistry.createRegistry(RemoteMidiPutServer.REGISTRY_PORT);
    } catch (RemoteException remoteException) {
      throw new RuntimeException(remoteException);
    }
  }

  public Registry registry() {
    return registry;
  }
}
