// code by gemini
package ch.alpine.curios.model;

import java.util.ArrayList;
import java.util.List;

public record Segment(Kind kind, String language, String content) {
  public enum Kind {
    PROSE,
    CODE
  }

  public static List<Segment> parse(String markdown) {
    List<Segment> segments = new ArrayList<>();
    String normalized = markdown.replace("\r\n", "\n");
    int n = normalized.length();
    int i = 0;
    int proseStart = 0;
    while (i < n) {
      int fenceStart = nextFenceLine(normalized, i, 0);
      if (fenceStart < 0)
        break;
      if (fenceStart > proseStart)
        segments.add(new Segment(Kind.PROSE, "", normalized.substring(proseStart, fenceStart)));
      int fenceLen = countBackticks(normalized, fenceStart);
      int lineEnd = normalized.indexOf('\n', fenceStart);
      if (lineEnd < 0)
        lineEnd = n;
      int langStart = fenceStart + fenceLen;
      while (langStart < lineEnd && Character.isWhitespace(normalized.charAt(langStart)))
        ++langStart;
      String lang = normalized.substring(langStart, lineEnd).trim();
      int codeStart = lineEnd < n ? lineEnd + 1 : n;
      int closeFence = nextFenceLine(normalized, codeStart, fenceLen);
      if (closeFence < 0) {
        segments.add(new Segment(Kind.CODE, lang, normalized.substring(codeStart)));
        return segments;
      }
      segments.add(new Segment(Kind.CODE, lang, normalized.substring(codeStart, closeFence)));
      int afterClose = normalized.indexOf('\n', closeFence);
      i = afterClose < 0 ? n : afterClose + 1;
      proseStart = i;
    }
    if (proseStart < n)
      segments.add(new Segment(Kind.PROSE, "", normalized.substring(proseStart)));
    return segments;
  }

  private static int countBackticks(String s, int pos) {
    int count = 0;
    while (pos + count < s.length() && s.charAt(pos + count) == '`')
      ++count;
    return count;
  }

  private static int nextFenceLine(String s, int from, int minClosingTicks) {
    int pos = from;
    while (pos <= s.length() - 3) {
      if (pos == 0 || s.charAt(pos - 1) == '\n') {
        int ticks = countBackticks(s, pos);
        if (ticks >= 3) {
          if (minClosingTicks == 0)
            return pos;
          if (ticks >= minClosingTicks) {
            int end = pos + ticks;
            while (end < s.length() && (s.charAt(end) == ' ' || s.charAt(end) == '\t'))
              ++end;
            if (end == s.length() || s.charAt(end) == '\n')
              return pos;
          }
        }
      }
      int nl = s.indexOf('\n', pos);
      if (nl < 0)
        return -1;
      pos = nl + 1;
    }
    return -1;
  }
}
