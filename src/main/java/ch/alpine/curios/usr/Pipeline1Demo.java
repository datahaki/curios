// code by jph
package ch.alpine.curios.usr;

import java.util.concurrent.CompletableFuture;

import ch.alpine.bridge.pro.VoidProvider;

class Pipeline1Demo implements VoidProvider {
  @Override
  public Void runStandalone() {
    System.out.println("Main thread starts: " + Thread.currentThread().getName());
    CompletableFuture<String> completableFuture = CompletableFuture.supplyAsync(() -> {
      // Stage 1: Fetch User ID
      StaticHelper.sleep(500);
      return "user_123";
    });
    String string = completableFuture.join();
    IO.println("join=" + string);
    completableFuture.thenApply(userId -> {
      // Stage 2: Fetch User Profile
      System.out.println("Fetching profile for: " + userId);
      StaticHelper.sleep(500);
      return "Alice (Admin)";
    }).thenApply(profile -> {
      // Stage 3: Format Output
      return "WELCOME " + profile.toUpperCase();
    }).thenAccept(result -> {
      // Final Stage: Consume the result (terminal operation)});
      System.out.println("Result received:" + result);
    });
    // Keep main thread alive long enough to see async output
    StaticHelper.sleep(2000);
    System.out.println("Main thread ends.");
    return null;
  }

  static void main() {
    new Pipeline1Demo().runStandalone();
  }
}
