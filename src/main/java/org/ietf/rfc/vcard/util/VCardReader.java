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
 * Read vCard 4 text. v2.1/v3 quoted-printable is not supported.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardReader {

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
      if ("BEGIN".equals(n) || "END".equals(n) || "VERSION".equals(n)) {
        continue;
      }
      card.addProperty(p);
    }
    return card;
  }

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

  private static String stripQuotes(String v) {
    if (v.length() >= 2 && v.charAt(0) == '"' && v.charAt(v.length() - 1) == '"') {
      return v.substring(1, v.length() - 1);
    }
    return v;
  }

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
