// code by gemini
package ch.alpine.curios.model;

import java.util.List;

public enum OllamaResponseSplitter {
  ;
  public static List<String> codeBlocks(String response, String language) {
    return Segment.parse(response).stream() //
        .filter(s -> s.kind() == Segment.Kind.CODE) //
        .filter(s -> language.isEmpty() || language.equalsIgnoreCase(s.language())) //
        .map(Segment::content) //
        .toList();
  }

  public static List<String> chunks(String response) {
    return Segment.parse(response).stream() //
        .map(Segment::content) //
        .toList();
  }
}
