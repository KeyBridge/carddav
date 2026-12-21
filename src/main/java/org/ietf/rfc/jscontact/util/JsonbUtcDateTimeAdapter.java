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
package org.ietf.rfc.jscontact.util;

import jakarta.json.bind.adapter.JsonbAdapter;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

/**
 * RFC 9553 UTCDateTime: RFC 3339, uppercase, offset Z, no trailing-zero fraction.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JsonbUtcDateTimeAdapter implements JsonbAdapter<Instant, String> {

  private static final DateTimeFormatter FMT = new DateTimeFormatterBuilder()
      .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
      .optionalStart()
      .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
      .optionalEnd()
      .appendLiteral('Z')
      .toFormatter();

  @Override
  public String adaptToJson(Instant obj) {
    if (obj == null) {
      return null;
    }
    OffsetDateTime odt = obj.atOffset(ZoneOffset.UTC);
    String formatted = FMT.format(odt);
    // drop trailing-zero fraction; keep non-zero nanos
    int dot = formatted.indexOf('.');
    if (dot >= 0) {
      int z = formatted.indexOf('Z', dot);
      String frac = formatted.substring(dot + 1, z);
      String trimmed = frac.replaceAll("0+$", "");
      if (trimmed.isEmpty()) {
        formatted = formatted.substring(0, dot) + "Z";
      } else {
        formatted = formatted.substring(0, dot + 1) + trimmed + "Z";
      }
    }
    return formatted.toUpperCase(java.util.Locale.ROOT);
  }

  @Override
  public Instant adaptFromJson(String obj) {
    if (obj == null || obj.isEmpty()) {
      return null;
    }
    return Instant.from(OffsetDateTime.parse(obj));
  }
}
