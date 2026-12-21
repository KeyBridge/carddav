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
 * RFC 6350 line folding and TEXT escaping, plus RFC 6868 parameter encoding.
 * <p>
 * Section 3.2: logical lines SHOULD fold at 75 octets excluding the CRLF;
 * multi-octet UTF-8 characters MUST remain contiguous. A fold is CRLF followed
 * by a single SPACE or HTAB; unfolding removes that three-character sequence
 * (unlike RFC 5322, which removes only CRLF). Section 3.4: in TEXT values,
 * BACKSLASH escapes COMMA, SEMICOLON (compound properties), BACKSLASH, and
 * NEWLINE as {@code \n} / {@code \N}. RFC 6868 Section 3 uses caret escapes in
 * parameter values: {@code ^n} (newline), {@code ^^} (caret), {@code ^'}
 * (DQUOTE); any other {@code ^X} is left in place.
 * <p>
 * This type is stateless. {@link VCardReader} and {@link VCardWriter} are the
 * public I/O surface; call this class only when folding or escaping a fragment.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardLineCodec {

  /**
   * RFC 6350 Section 3.2 maximum physical-line width in octets, excluding the
   * CRLF. Continuation lines use {@code FOLD_OCTETS - 1} of content because the
   * leading SPACE counts toward the 75.
   */
  public static final int FOLD_OCTETS = 75;

  /**
   * Not instantiable.
   */
  private VCardLineCodec() {
  }

  /**
   * Unfolds physical lines into logical lines (RFC 6350 Section 3.2).
   * <p>
   * Removes CRLF or LF immediately followed by SPACE or HTAB. Also accepts
   * LF-only input so files that are not strict CRLF still unfold. Does not
   * unescape TEXT or parameters.
   * @param text folded vCard text; {@code null} yields {@code null}
   * @return the same text with fold sequences removed; {@code null} if
   *         {@code text} is {@code null}
   */
  public static String unfold(String text) {
    if (text == null) {
      return null;
    }
    return text.replace("\r\n ", "").replace("\r\n\t", "")
        .replace("\n ", "").replace("\n\t", "");
  }

  /**
   * Folds a logical content line at 75 octets (RFC 6350 Section 3.2).
   * <p>
   * UTF-8 sequences are not split. After the first break, each continuation
   * is {@code CRLF} + SPACE and then at most 74 octets of content (the SPACE
   * counts toward 75). {@code null} yields an empty string.
   * @param line one logical content line without a trailing CRLF; {@code null}
   *             is treated as empty
   * @return folded text using CRLF+SPACE; never {@code null}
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
        limit = FOLD_OCTETS - 1; // continuation SPACE counts toward 75 octets
      }
    }
    return out.toString();
  }

  /**
   * Exclusive end index of a prefix of {@code s} starting at {@code start}
   * whose UTF-8 encoding is at most {@code maxOctets} (RFC 6350 Section 3.2:
   * multi-octet characters stay contiguous).
   * @param s         source string; must not be {@code null}
   * @param start     inclusive char index
   * @param maxOctets maximum UTF-8 length of the slice, in octets
   * @return exclusive char index; at least {@code start + 1} when a single code
   *         point exceeds {@code maxOctets}, so folding still makes progress
   */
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

  /**
   * Decodes RFC 6350 Section 3.4 TEXT escapes: {@code \n}/{@code \N} to newline,
   * {@code \\} {@code \;} {@code \,} to the literal character.
   * <p>
   * A BACKSLASH followed by any other character is left as BACKSLASH (the
   * following character is not consumed). {@code null} yields {@code null}.
   * @param value escaped TEXT; {@code null} yields {@code null}
   * @return unescaped value, or {@code null} if {@code value} is {@code null}
   */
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

  /**
   * Encodes RFC 6350 Section 3.4 TEXT escapes: BACKSLASH, SEMICOLON, COMMA,
   * then NEWLINE as {@code \n} (not CRLF).
   * @param value decoded TEXT; {@code null} yields an empty string
   * @return escaped value; never {@code null}
   */
  public static String escapeText(String value) {
    if (value == null) {
      return "";
    }
    return value.replace("\\", "\\\\")
        .replace(";", "\\;")
        .replace(",", "\\,")
        .replace("\n", "\\n");
  }

  /**
   * Decodes RFC 6868 Section 3 parameter escapes: {@code ^n} to newline,
   * {@code ^'} to DQUOTE, {@code ^^} to caret.
   * <p>
   * A caret followed by any other character is left in place (RFC 6868: parsers
   * MUST leave both the {@code ^} and the following character). {@code null}
   * yields {@code null}.
   * @param value escaped parameter value; {@code null} yields {@code null}
   * @return unescaped value, or {@code null} if {@code value} is {@code null}
   */
  public static String unescapeParam(String value) {
    if (value == null) {
      return null;
    }
    // RFC 6868 §3: ^n newline, ^' DQUOTE, ^^ caret; other ^X left in place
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

  /**
   * Encodes RFC 6868 Section 3 parameter escapes: caret to {@code ^^}, newline
   * to {@code ^n}, DQUOTE to {@code ^'}.
   * @param value decoded parameter value; {@code null} yields an empty string
   * @return escaped value; never {@code null}
   */
  public static String escapeParam(String value) {
    if (value == null) {
      return "";
    }
    return value.replace("^", "^^")
        .replace("\n", "^n")
        .replace("\"", "^'");
  }

  /**
   * Splits on an unescaped separator (RFC 6350 Section 3.4).
   * <p>
   * An escaped separator is not a delimiter. Escape sequences are kept in the
   * returned parts (BACKSLASH plus the next character) so a later
   * {@link #unescapeText(String)} can decode them. A trailing BACKSLASH with
   * no following character is kept as a literal BACKSLASH. {@code null} yields
   * an empty list, not {@code null}.
   * @param value text to split; {@code null} yields an empty list
   * @param sep   separator, typically {@code ';'} (components) or {@code ','}
   *              (list values)
   * @return parts in order, including empty segments; never {@code null}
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
        cur.append('\\').append(c); // keep the escape for unescapeText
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
