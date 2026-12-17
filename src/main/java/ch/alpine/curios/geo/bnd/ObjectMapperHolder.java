// code by gemini
package ch.alpine.curios.geo.bnd;

import com.bedatadriven.jackson.datatype.jts.JtsModule;
import com.fasterxml.jackson.databind.ObjectMapper;

class ObjectMapperHolder {
  public static final ObjectMapper INSTANCE = create();

  private static ObjectMapper create() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JtsModule());
    return objectMapper;
  }
}
