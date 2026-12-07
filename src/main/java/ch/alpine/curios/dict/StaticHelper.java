// code by jph
package ch.alpine.curios.dict;

import java.nio.file.Path;

import ch.alpine.tensor.ext.HomeDirectory;

public enum StaticHelper {
  ;
  public static final Path ROOT = HomeDirectory.Database.resolve("freedict");
}
