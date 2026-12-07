// code by jph
package ch.alpine.curios.dict;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import ch.alpine.tensor.ext.HomeDirectory;

enum WordlistExtract {
  ;
  static boolean take(String string) {
    if (10 < string.length())
      return false;
    if (string.contains(" "))
      return false;
    return true;
  }

  static void main() throws IOException {
    DictCollection dictCollection = DictDiscovery.of(StaticHelper.ROOT);
    Optional<Dict> optional = dictCollection.filter("eng-fra").findFirst();
    Dict dict = optional.orElseThrow();
    Path path = HomeDirectory.Database.resolve("wordlist_en.txt");
    try (PrintWriter printWriter = new PrintWriter(Files.newBufferedWriter(path))) {
      dict.keySet().stream() //
          .filter(WordlistExtract::take) //
          .sorted() //
          .forEach(printWriter::println);
    }
  }
}
