// code by jph
package ch.alpine.curios.dict;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.ext.UserName;

class DictCollectionTest {
  @Test
  void test() {
    assertTrue(UserName.is("datahaki"));
    DictCollection dictCollection = DictDiscovery.of(StaticHelper.ROOT);
    Optional<Dict> optional = dictCollection.filter("eng-fra").findFirst();
    Dict dict = optional.orElseThrow();
    dict.keySet().stream().limit(10).forEach(IO::println);
  }
}
