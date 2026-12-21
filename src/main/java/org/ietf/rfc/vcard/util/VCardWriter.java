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
 * Write vCard 4 text (RFC 6350). VERSION:4.0 immediately after BEGIN:VCARD.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardWriter {

  private static final DateTimeFormatter DATE = DateTimeFormatter.BASIC_ISO_DATE;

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

  private static String compactTimestamp(Instant instant) {
    String rfc = new JsonbUtcDateTimeAdapter().adaptToJson(instant);
    // vCard TIMESTAMP often omits separators: 20191015T231000Z
    return rfc.replace("-", "").replace(":", "");
  }

  private static String formatPartial(DateAndOrTime d) {
    StringBuilder sb = new StringBuilder();
    if (d.getYear() != null) {
      sb.append(String.format("%04d", d.getYear()));
    } else {
      sb.append("--");
    }
    if (d.getMonth() != null) {
      if (d.getYear() == null) {
        // already --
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
