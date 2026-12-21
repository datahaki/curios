// code by jph
package ch.alpine.curios.model;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.Serialization;

class MessageStackTest {
  @Test
  void test() {
    MessageStack messageStack = new MessageStack();
    messageStack.add(Role.USER, "hola");
    messageStack.add(Role.ASSISTANT, "que tal");
    Serialization.copy(messageStack);
  }
}
