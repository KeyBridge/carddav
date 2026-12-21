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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.ietf.rfc.jscontact.util.JsonbUtcDateTimeAdapter;
import org.ietf.rfc.vcard.DateAndOrTime;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.VCardParameter;
import org.ietf.rfc.vcard.VCardProperty;
import org.ietf.rfc.vcard.type.VCardValueType;

/**
 * Public writer for RFC 6350 vCard 4 text.
 * <p>
 * Emits {@code BEGIN:VCARD}, then {@code VERSION:4.0} immediately after BEGIN
 * (Sections 6.1.1 and 6.7.9), then folded content lines (Section 3.2), then
 * {@code END:VCARD} (Section 6.1.2). Line delimiter is CRLF. Property and
 * parameter names are upper-case on output (Section 3.3 recommendation).
 * BEGIN/END/VERSION properties on the AST, if present, are not written again.
 * The VALUE parameter is omitted when it matches
 * {@link VCardValueType#defaultFor(String)} (Section 5.2: VALUE is OPTIONAL).
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardWriter {

  /**
   * RFC 6350 Section 4.3.1 basic DATE format ({@code yyyymmdd}), via
   * {@link DateTimeFormatter#BASIC_ISO_DATE}.
   */
  private static final DateTimeFormatter DATE = DateTimeFormatter.BASIC_ISO_DATE;

  /**
   * Serializes a card to RFC 6350 text with folded lines.
   * <p>
   * {@code null} {@code card} still yields a minimal
   * {@code BEGIN:VCARD} / {@code VERSION:4.0} / {@code END:VCARD} entity.
   * Properties with a {@code null} name are skipped. Each content line is
   * folded at 75 octets ({@link VCardLineCodec#fold(String)}).
   * @param card card to write; {@code null} is treated as an empty property list
   * @return vCard 4 text ending with {@code END:VCARD} and CRLF; never {@code null}
   */
  public String write(VCard card) {
    StringBuilder sb = new StringBuilder();
    sb.append("BEGIN:VCARD\r\n");
    sb.append("VERSION:4.0\r\n");
    if (card != null) {
      for (VCardProperty p : card.getProperties()) {
        if (p == null || p.getName() == null) {
          continue;
        }
        if ("BEGIN".equalsIgnoreCase(p.getName()) || "END".equalsIgnoreCase(p.getName())
            || "VERSION".equalsIgnoreCase(p.getName())) {
          continue;
        }
        sb.append(VCardLineCodec.fold(formatLine(p))).append("\r\n");
      }
    }
    sb.append("END:VCARD\r\n");
    return sb.toString();
  }

  /**
   * Formats one unfolded content line: {@code [group.]NAME;PARAM=…:value}
   * (RFC 6350 Section 3.3).
   * <p>
   * Inserts {@code ;VALUE=} only when {@link VCardProperty#getValueType()}
   * differs from the name default and no VALUE parameter is already present.
   * @param p property with a non-{@code null} name; must not be {@code null}
   * @return logical content line without a trailing CRLF; never {@code null}
   */
  private static String formatLine(VCardProperty p) {
    StringBuilder sb = new StringBuilder();
    if (p.getGroup() != null && !p.getGroup().isEmpty()) {
      sb.append(p.getGroup()).append('.');
    }
    sb.append(p.getName().toUpperCase(Locale.ROOT));
    String def = VCardValueType.defaultFor(p.getName());
    boolean wroteValue = false;
    for (VCardParameter param : p.getParameters()) {
      if (param.getName() == null) {
        continue;
      }
      if ("VALUE".equalsIgnoreCase(param.getName())) {
        wroteValue = true;
      }
      sb.append(';').append(param.getName().toUpperCase(Locale.ROOT)).append('=');
      sb.append(formatParamValues(param.getValues()));
    }
    if (p.getValueType() != null && !p.getValueType().equalsIgnoreCase(def) && !wroteValue) {
      sb.append(";VALUE=").append(p.getValueType());
    }
    sb.append(':').append(formatValue(p));
    return sb.toString();
  }

  /**
   * Formats a possibly multi-valued parameter (RFC 6350 Section 5; RFC 6868
   * escape, then DQUOTE if the escaped text contains {@code ;}, {@code :}, or
   * {@code ,}).
   * @param values decoded parameter values; {@code null} or empty yields an
   *               empty string
   * @return {@code value*("," value)} fragment; never {@code null}
   */
  private static String formatParamValues(List<String> values) {
    if (values == null || values.isEmpty()) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < values.size(); i++) {
      if (i > 0) {
        sb.append(',');
      }
      String raw = VCardLineCodec.escapeParam(values.get(i));
      boolean quote = raw.indexOf(';') >= 0 || raw.indexOf(':') >= 0 || raw.indexOf(',') >= 0;
      if (quote) {
        sb.append('"').append(raw).append('"');
      } else {
        sb.append(raw);
      }
    }
    return sb.toString();
  }

  /**
   * Formats the property value from the first non-empty typed slot: TIMESTAMP,
   * DATE, DATE-AND-OR-TIME, structured components, then comma-separated TEXT
   * (RFC 6350 Sections 3.4 and 4).
   * @param p property whose value slots to read; must not be {@code null}
   * @return escaped right-hand side; never {@code null}
   */
  private static String formatValue(VCardProperty p) {
    if (p.getTimestampValue() != null) {
      return compactTimestamp(p.getTimestampValue());
    }
    if (p.getDateValue() != null) {
      return p.getDateValue().format(DATE);
    }
    if (p.getDateAndOrTime() != null) {
      return formatPartial(p.getDateAndOrTime());
    }
    if (p.getStructuredValues() != null && !p.getStructuredValues().isEmpty()) {
      return formatStructured(p.getStructuredValues());
    }
    StringBuilder sb = new StringBuilder();
    List<String> texts = p.getTextValues();
    for (int i = 0; i < texts.size(); i++) {
      if (i > 0) {
        sb.append(',');
      }
      sb.append(VCardLineCodec.escapeText(texts.get(i)));
    }
    return sb.toString();
  }

  /**
   * RFC 6350 Section 4.3.5 TIMESTAMP in basic format ({@code yyyymmddThhmmssZ}),
   * derived from the RFC 3339 UTC spelling used by
   * {@link JsonbUtcDateTimeAdapter}.
   * @param instant complete timestamp; must not be {@code null}
   * @return basic-format UTC timestamp; never {@code null}
   */
  private static String compactTimestamp(Instant instant) {
    String rfc = new JsonbUtcDateTimeAdapter().adaptToJson(instant);
    // RFC 6350 §4.3.5 basic format: 20191015T231000Z, not RFC 3339 with hyphens/colons
    return rfc.replace("-", "").replace(":", "");
  }

  /**
   * RFC 6350 Section 4.3.1 truncated or reduced DATE from a
   * {@link DateAndOrTime}: {@code yyyymmdd}, {@code yyyy}, {@code --mmdd},
   * {@code --mm}, or {@code ---dd}. Time-of-day fields are not written.
   * @param d structured date; must not be {@code null}
   * @return basic-format date fragment; never {@code null}
   */
  private static String formatPartial(DateAndOrTime d) {
    StringBuilder sb = new StringBuilder();
    if (d.getYear() != null) {
      sb.append(String.format("%04d", d.getYear()));
    } else {
      sb.append("--");
    }
    if (d.getMonth() != null) {
      if (d.getYear() == null) {
        // RFC 6350 §4.3.1: truncated month-day already starts with "--"
      }
      sb.append(String.format("%02d", d.getMonth()));
    }
    if (d.getDay() != null) {
      if (d.getYear() == null && d.getMonth() == null) {
        sb.append("---");
      }
      sb.append(String.format("%02d", d.getDay()));
    }
    return sb.toString();
  }

  /**
   * Structured compound value: {@code ';'} between components, {@code ','}
   * within a component, TEXT-escaped (RFC 6350 Section 3.4; N/ADR per RFC 9554
   * Sections 2.1 and 2.2).
   * <p>
   * A {@code null} inner list is skipped (no extra comma) but the surrounding
   * semicolon still appears from the outer index, preserving empty component
   * positions.
   * @param structured outer components, inner comma-lists; must not be
   *                   {@code null}
   * @return escaped structured value; never {@code null}
   */
  private static String formatStructured(List<List<String>> structured) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < structured.size(); i++) {
      if (i > 0) {
        sb.append(';');
      }
      List<String> inner = structured.get(i);
      if (inner == null) {
        continue;
      }
      for (int j = 0; j < inner.size(); j++) {
        if (j > 0) {
          sb.append(',');
        }
        sb.append(VCardLineCodec.escapeText(inner.get(j)));
      }
    }
    return sb.toString();
  }
}
