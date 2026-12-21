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

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.ietf.rfc.vcard.DateAndOrTime;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.VCardParameter;
import org.ietf.rfc.vcard.VCardProperty;
import org.ietf.rfc.vcard.type.VCardValueType;

/**
 * Public reader for RFC 6350 vCard 4 text.
 * <p>
 * Unfolds physical lines (Section 3.2), parses each content line (Section 3.3),
 * applies RFC 6868 parameter decoding, and types values from the VALUE
 * parameter or {@link VCardValueType#defaultFor(String)} (Section 5.2).
 * BEGIN, END, and VERSION are syntactic (Sections 6.1.1, 6.1.2, 6.7.9) and
 * are not stored on {@link VCard}. vCard 2.1/3 quoted-printable is not
 * supported. Charset is UTF-8 (Section 3.1).
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardReader {

  /**
   * Parses one vCard 4 text entity into a {@link VCard}.
   * <p>
   * {@code null} or empty input yields an empty card, not {@code null}. Line
   * endings are normalized to LF before unfolding so CRLF, CR, and LF files
   * all parse. Lines without a colon, and BEGIN/END/VERSION, are skipped.
   * @param text RFC 6350 text; {@code null} or empty yields an empty
   *             {@link VCard}
   * @return parsed card; never {@code null}
   */
  public VCard read(String text) {
    if (text == null || text.isEmpty()) {
      return new VCard();
    }
    String unfolded = VCardLineCodec.unfold(text.replace("\r\n", "\n").replace('\r', '\n'));
    VCard card = new VCard();
    for (String raw : unfolded.split("\n")) {
      String line = raw.trim();
      if (line.isEmpty()) {
        continue;
      }
      VCardProperty p = parseLine(line);
      if (p == null) {
        continue;
      }
      String n = p.nameUpper();
      // RFC 6350 §3.3: BEGIN/END/VERSION are not contentline properties
      if ("BEGIN".equals(n) || "END".equals(n) || "VERSION".equals(n)) {
        continue;
      }
      card.addProperty(p);
    }
    return card;
  }

  /**
   * Parses one unfolded content line into a property (RFC 6350 Section 3.3).
   * <p>
   * Splits on the first colon that is not inside DQUOTE. The name may include
   * a group prefix ({@code group.name}). Parameters are {@code ;}-separated
   * and RFC 6868-decoded. VALUE comes from the VALUE parameter or
   * {@link VCardValueType#defaultFor(String)}.
   * @param line unfolded content line without a trailing CRLF; must not be
   *             {@code null}
   * @return the property, or {@code null} when the line has no unquoted colon
   *         or an empty name part
   */
  static VCardProperty parseLine(String line) {
    int colon = indexOfUnquoted(line, ':');
    if (colon < 0) {
      return null;
    }
    String meta = line.substring(0, colon);
    String value = line.substring(colon + 1);
    VCardProperty p = new VCardProperty();
    List<String> parts = splitParams(meta);
    if (parts.isEmpty()) {
      return null;
    }
    String namePart = parts.get(0);
    int dot = namePart.indexOf('.');
    if (dot > 0) {
      p.setGroup(namePart.substring(0, dot));
      p.setName(namePart.substring(dot + 1));
    } else {
      p.setName(namePart);
    }
    for (int i = 1; i < parts.size(); i++) {
      parseParam(p, parts.get(i));
    }
    String valueType = p.parameter("VALUE");
    if (valueType == null) {
      valueType = VCardValueType.defaultFor(p.getName());
    }
    p.setValueType(valueType);
    applyValue(p, value, valueType);
    return p;
  }

  /**
   * Fills the property value slots from the raw right-hand side (RFC 6350
   * Sections 3.4 and 4).
   * <p>
   * N, ADR, ORG, GENDER, and CLIENTPIDMAP are structured ({@code ';'}
   * components, {@code ','} lists). TIMESTAMP and DATE promote to
   * {@link Instant} / {@link LocalDate} when complete; DATE-AND-OR-TIME that
   * is a complete date becomes {@link LocalDate}, otherwise
   * {@link DateAndOrTime}. Other types become unescaped TEXT lists.
   * @param p         property to fill; must not be {@code null}
   * @param raw       escaped right-hand side after the colon; must not be
   *                  {@code null}
   * @param valueType VALUE token, already defaulted; may be {@code null}
   */
  private static void applyValue(VCardProperty p, String raw, String valueType) {
    String name = p.nameUpper();
    boolean structured = "N".equals(name) || "ADR".equals(name) || "ORG".equals(name)
        || "GENDER".equals(name) || "CLIENTPIDMAP".equals(name);
    if (structured) {
      List<String> comps = VCardLineCodec.splitUnescaped(raw, ';');
      List<List<String>> structuredValues = new ArrayList<>();
      for (String c : comps) {
        List<String> inner = VCardLineCodec.splitUnescaped(c, ',');
        List<String> decoded = new ArrayList<>();
        for (String item : inner) {
          decoded.add(VCardLineCodec.unescapeText(item));
        }
        structuredValues.add(decoded);
      }
      p.setStructuredValues(structuredValues);
      if (!structuredValues.isEmpty() && !structuredValues.get(0).isEmpty()) {
        p.getTextValues().add(structuredValues.get(0).get(0));
      }
      return;
    }
    if (VCardValueType.TIMESTAMP.equalsIgnoreCase(valueType)) {
      Instant ts = parseTimestamp(raw);
      if (ts != null) {
        p.setTimestampValue(ts);
        return;
      }
    }
    if (VCardValueType.DATE.equalsIgnoreCase(valueType)) {
      LocalDate d = parseDate(raw);
      if (d != null) {
        p.setDateValue(d);
        return;
      }
    }
    if (VCardValueType.DATE_AND_OR_TIME.equalsIgnoreCase(valueType)) {
      DateAndOrTime partial = parseDateAndOrTime(raw);
      if (partial != null && partial.isCompleteDate()) {
        p.setDateValue(partial.toLocalDate());
      } else {
        p.setDateAndOrTime(partial);
      }
      return;
    }
    List<String> texts = VCardLineCodec.splitUnescaped(raw, ',');
    List<String> decoded = new ArrayList<>();
    for (String t : texts) {
      decoded.add(VCardLineCodec.unescapeText(t));
    }
    p.setTextValues(decoded);
  }

  /**
   * Parses a complete TIMESTAMP (RFC 6350 Section 4.3.5) to {@link Instant}.
   * <p>
   * Accepts basic format {@code yyyymmddThhmmssZ} by inserting RFC 3339
   * separators, then {@link Instant#parse(CharSequence)}. Parse failure
   * returns {@code null} so the caller can fall through to TEXT.
   * @param raw timestamp text; must not be {@code null}
   * @return instant, or {@code null} if the value is not a complete timestamp
   */
  private static Instant parseTimestamp(String raw) {
    try {
      String s = raw.trim();
      if (s.matches("\\d{8}T\\d{6}Z")) {
        s = s.substring(0, 4) + "-" + s.substring(4, 6) + "-" + s.substring(6, 8)
            + "T" + s.substring(9, 11) + ":" + s.substring(11, 13) + ":" + s.substring(13, 15) + "Z";
      }
      return Instant.parse(s);
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  /**
   * Parses a complete DATE (RFC 6350 Section 4.3.1 basic format {@code yyyymmdd},
   * or ISO-8601 extended {@code yyyy-MM-dd}).
   * <p>
   * Truncated and reduced-accuracy dates are not accepted here; those belong
   * on {@link DateAndOrTime}. Parse failure returns {@code null}.
   * @param raw date text; must not be {@code null}
   * @return date, or {@code null} if the value is not a complete calendar date
   */
  private static LocalDate parseDate(String raw) {
    try {
      String s = raw.trim();
      if (s.matches("\\d{8}")) {
        return LocalDate.parse(s, DateTimeFormatter.BASIC_ISO_DATE);
      }
      return LocalDate.parse(s);
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  /**
   * Parses a DATE-AND-OR-TIME (RFC 6350 Section 4.3.4) into a structured
   * {@link DateAndOrTime}.
   * <p>
   * Recognized forms: {@code yyyymmdd}, {@code yyyy-MM-dd}, truncated
   * {@code --mmdd}, and year-only {@code yyyy}. TIME-only ({@code T…}) and
   * other truncated forms ({@code ---dd}, {@code yyyy-mm}) are not filled;
   * the returned object then has a {@code null} year. Number-format errors
   * return the partially filled instance.
   * @param raw date-and-or-time text; must not be {@code null}
   * @return structured value; never {@code null}
   */
  private static DateAndOrTime parseDateAndOrTime(String raw) {
    DateAndOrTime d = new DateAndOrTime();
    String s = raw.trim();
    try {
      if (s.matches("\\d{8}")) {
        d.setYear(Integer.parseInt(s.substring(0, 4)));
        d.setMonth(Integer.parseInt(s.substring(4, 6)));
        d.setDay(Integer.parseInt(s.substring(6, 8)));
        return d;
      }
      if (s.matches("\\d{4}-\\d{2}-\\d{2}")) {
        d.setYear(Integer.parseInt(s.substring(0, 4)));
        d.setMonth(Integer.parseInt(s.substring(5, 7)));
        d.setDay(Integer.parseInt(s.substring(8, 10)));
        return d;
      }
      if (s.matches("--\\d{2}\\d{2}")) {
        d.setMonth(Integer.parseInt(s.substring(2, 4)));
        d.setDay(Integer.parseInt(s.substring(4, 6)));
        return d;
      }
      if (s.matches("\\d{4}")) {
        d.setYear(Integer.parseInt(s));
        return d;
      }
    } catch (NumberFormatException e) {
      return d;
    }
    d.setYear(null);
    return d;
  }

  /**
   * Parses one {@code name=value,value} parameter spec onto the property
   * (RFC 6350 Section 5; RFC 6868 unescape).
   * <p>
   * A spec with no {@code =} is stored as a nameless-value parameter (name
   * only). Quoted values have their surrounding DQUOTE stripped after split.
   * @param p    property to receive the parameter; must not be {@code null}
   * @param spec one {@code ;}-separated parameter fragment; must not be
   *             {@code null}
   */
  private static void parseParam(VCardProperty p, String spec) {
    int eq = spec.indexOf('=');
    VCardParameter param = new VCardParameter();
    if (eq < 0) {
      param.setName(spec);
      p.addParameter(param);
      return;
    }
    param.setName(spec.substring(0, eq));
    String rest = spec.substring(eq + 1);
    for (String v : splitParamValues(rest)) {
      param.addValue(VCardLineCodec.unescapeParam(stripQuotes(v)));
    }
    p.addParameter(param);
  }

  /**
   * Splits a parameter value list on unquoted COMMA (RFC 6350 Section 5).
   * @param rest text after {@code =}; must not be {@code null}
   * @return value fragments including quotes; never {@code null}, always at
   *         least one element
   */
  private static List<String> splitParamValues(String rest) {
    List<String> out = new ArrayList<>();
    StringBuilder cur = new StringBuilder();
    boolean quoted = false;
    for (int i = 0; i < rest.length(); i++) {
      char c = rest.charAt(i);
      if (c == '"') {
        quoted = !quoted;
        cur.append(c);
      } else if (c == ',' && !quoted) {
        out.add(cur.toString());
        cur.setLength(0);
      } else {
        cur.append(c);
      }
    }
    out.add(cur.toString());
    return out;
  }

  /**
   * Removes a surrounding DQUOTE pair used as the RFC 6350 Section 5 quoted
   * {@code param-value} delimiter.
   * @param v raw fragment; must not be {@code null}
   * @return inner text when quoted, otherwise {@code v} unchanged
   */
  private static String stripQuotes(String v) {
    if (v.length() >= 2 && v.charAt(0) == '"' && v.charAt(v.length() - 1) == '"') {
      return v.substring(1, v.length() - 1);
    }
    return v;
  }

  /**
   * Splits the left-hand side of a content line on unquoted SEMICOLON
   * (RFC 6350 Section 3.3: {@code name *(";" param)}).
   * @param meta text before the colon; must not be {@code null}
   * @return name then parameters; never {@code null}, always at least one
   *         element
   */
  private static List<String> splitParams(String meta) {
    List<String> parts = new ArrayList<>();
    StringBuilder cur = new StringBuilder();
    boolean quoted = false;
    for (int i = 0; i < meta.length(); i++) {
      char c = meta.charAt(i);
      if (c == '"') {
        quoted = !quoted;
        cur.append(c);
      } else if (c == ';' && !quoted) {
        parts.add(cur.toString());
        cur.setLength(0);
      } else {
        cur.append(c);
      }
    }
    parts.add(cur.toString());
    return parts;
  }

  /**
   * Index of {@code ch} not inside DQUOTE, or {@code -1} if none.
   * <p>
   * Used to find the content-line colon that separates parameters from the
   * value (RFC 6350 Section 3.3); a colon inside a quoted parameter value is
   * not that separator (Section 5).
   * @param s  line to scan; must not be {@code null}
   * @param ch character to find, typically {@code ':'}
   * @return char index, or {@code -1} when {@code ch} occurs only inside quotes
   *         or not at all
   */
  private static int indexOfUnquoted(String s, char ch) {
    boolean quoted = false;
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c == '"') {
        quoted = !quoted;
      } else if (c == ch && !quoted) {
        return i;
      }
    }
    return -1;
  }
}
