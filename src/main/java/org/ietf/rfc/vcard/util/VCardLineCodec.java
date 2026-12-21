/*
 * Copyright 2026 Key Bridge.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.ietf.rfc.vcard.util;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * RFC 6350 line folding and TEXT escaping, RFC 6868 parameter encoding.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardLineCodec {

  public static final int FOLD_OCTETS = 75;

  private VCardLineCodec() {
  }

  public static String unfold(String text) {
    if (text == null) {
      return null;
    }
    return text.replace("\r\n ", "").replace("\r\n\t", "")
        .replace("\n ", "").replace("\n\t", "");
  }

  /**
   * Fold a content line at 75 octets. UTF-8 sequences are not split.
   */
  public static String fold(String line) {
    if (line == null) {
      return "";
    }
    byte[] bytes = line.getBytes(StandardCharsets.UTF_8);
    if (bytes.length <= FOLD_OCTETS) {
      return line;
    }
    StringBuilder out = new StringBuilder();
    int offset = 0;
    int limit = FOLD_OCTETS;
    while (offset < line.length()) {
      int end = charIndexForOctets(line, offset, limit);
      out.append(line, offset, end);
      offset = end;
      if (offset < line.length()) {
        out.append("\r\n ");
        limit = FOLD_OCTETS - 1;
      }
    }
    return out.toString();
  }

  private static int charIndexForOctets(String s, int start, int maxOctets) {
    int octets = 0;
    int i = start;
    while (i < s.length()) {
      int cp = s.codePointAt(i);
      int len = new String(Character.toChars(cp)).getBytes(StandardCharsets.UTF_8).length;
      if (octets + len > maxOctets) {
        break;
      }
      octets += len;
      i += Character.charCount(cp);
    }
    return i == start ? Math.min(start + 1, s.length()) : i;
  }

  public static String unescapeText(String value) {
    if (value == null) {
      return null;
    }
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < value.length(); i++) {
      char c = value.charAt(i);
      if (c == '\\' && i + 1 < value.length()) {
        char n = value.charAt(i + 1);
        if (n == 'n' || n == 'N') {
          sb.append('\n');
          i++;
        } else if (n == '\\' || n == ';' || n == ',') {
          sb.append(n);
          i++;
        } else {
          sb.append(c);
        }
      } else {
        sb.append(c);
      }
    }
    return sb.toString();
  }

  public static String escapeText(String value) {
    if (value == null) {
      return "";
    }
    return value.replace("\\", "\\\\")
        .replace(";", "\\;")
        .replace(",", "\\,")
        .replace("\n", "\\n");
  }

  public static String unescapeParam(String value) {
    if (value == null) {
      return null;
    }
    // RFC 6868
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < value.length(); i++) {
      char c = value.charAt(i);
      if (c == '^' && i + 1 < value.length()) {
        char n = value.charAt(i + 1);
        if (n == 'n') {
          sb.append('\n');
          i++;
        } else if (n == '\'') {
          sb.append('"');
          i++;
        } else if (n == '^') {
          sb.append('^');
          i++;
        } else {
          sb.append(c);
        }
      } else {
        sb.append(c);
      }
    }
    return sb.toString();
  }

  public static String escapeParam(String value) {
    if (value == null) {
      return "";
    }
    return value.replace("^", "^^")
        .replace("\n", "^n")
        .replace("\"", "^'");
  }

  /**
   * Split on unescaped separator.
   */
  public static List<String> splitUnescaped(String value, char sep) {
    List<String> parts = new ArrayList<>();
    if (value == null) {
      return parts;
    }
    StringBuilder cur = new StringBuilder();
    boolean escaped = false;
    for (int i = 0; i < value.length(); i++) {
      char c = value.charAt(i);
      if (escaped) {
        cur.append('\\').append(c);
        escaped = false;
      } else if (c == '\\') {
        escaped = true;
      } else if (c == sep) {
        parts.add(cur.toString());
        cur.setLength(0);
      } else {
        cur.append(c);
      }
    }
    if (escaped) {
      cur.append('\\');
    }
    parts.add(cur.toString());
    return parts;
  }
}
