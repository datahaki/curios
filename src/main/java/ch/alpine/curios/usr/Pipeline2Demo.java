// code by jph
package ch.alpine.curios.usr;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import ch.alpine.bridge.pro.VoidProvider;

class Pipeline2Demo implements VoidProvider {
  @Override
  public Void runStandalone() {
    System.out.println("Main thread starts: " + Thread.currentThread().getName());
    CompletableFuture<String> completableFuture = CompletableFuture.supplyAsync(() -> {
      // Stage 1: Fetch User ID
      StaticHelper.sleep(2000);
      return "user_123";
    }) //
        .orTimeout(1, TimeUnit.SECONDS) //
        .exceptionally(ex -> {
          return "no can do!";
        });
    // completableFuture.get();
    String join = completableFuture.join();
    IO.println(join);
    return null;
  }

  static void main() {
    new Pipeline2Demo().runStandalone();
  }
}
