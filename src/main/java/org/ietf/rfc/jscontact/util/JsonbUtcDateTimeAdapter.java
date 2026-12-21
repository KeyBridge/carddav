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
 * JSON-B adapter for RFC 9553 Section 1.4.5 UTCDateTime, stored as {@link Instant}.
 * <p>
 * UTCDateTime is a RFC 3339 {@code date-time} String with further restrictions: letters MUST
 * be uppercase, the offset MUST be {@code Z}, fractional seconds MUST NOT appear unless they
 * are non-zero, and they MUST NOT have trailing zeros. Example: {@code 2010-10-10T10:10:10.003Z}
 * is conformant; {@code 2010-10-10T10:10:10.000Z} is invalid and MUST be
 * {@code 2010-10-10T10:10:10Z}. Card {@code created}/{@code updated}, Timestamp {@code utc},
 * and Note {@code created} use this type.
 * <p>
 * Write always emits UTC with offset {@code Z} and strips a trailing-zero fraction. Read
 * accepts a RFC 3339 date-time via {@link OffsetDateTime#parse(CharSequence)} and converts to
 * {@link Instant}; {@code null} or empty becomes {@code null}.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JsonbUtcDateTimeAdapter implements JsonbAdapter<Instant, String> {

  /**
   * RFC 3339 {@code date-time} with literal {@code T}/{@code Z} and optional 0–9 digit
   * fraction. Trailing zeros in the fraction are stripped in {@link #adaptToJson(Instant)}
   * because this formatter may still emit them, which RFC 9553 Section 1.4.5 forbids.
   */
  private static final DateTimeFormatter FMT = new DateTimeFormatterBuilder()
      .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
      .optionalStart()
      .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
      .optionalEnd()
      .appendLiteral('Z')
      .toFormatter();

  /**
   * {@inheritDoc}
   * <p>
   * Formats {@code obj} as RFC 9553 UTCDateTime: UTC, uppercase, offset {@code Z}, fractional
   * seconds only when non-zero and without trailing zeros. {@code null} becomes JSON
   * {@code null}.
   * @param obj instant to encode; {@code null} yields {@code null}
   * @return UTCDateTime string, or {@code null} when {@code obj} is {@code null}
   */
  @Override
  public String adaptToJson(Instant obj) {
    if (obj == null) {
      return null;
    }
    OffsetDateTime odt = obj.atOffset(ZoneOffset.UTC);
    String formatted = FMT.format(odt);
    // RFC 9553 §1.4.5: drop trailing-zero fraction; keep non-zero nanos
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

  /**
   * {@inheritDoc}
   * <p>
   * Parses a RFC 3339 date-time to {@link Instant}. {@code null} or empty becomes
   * {@code null}. Input is not required to already use uppercase letters or offset {@code Z};
   * write will emit the Section 1.4.5 form.
   * @param obj UTCDateTime or other RFC 3339 date-time; {@code null} or empty yields {@code null}
   * @return instant, or {@code null} when {@code obj} is {@code null} or empty
   */
  @Override
  public Instant adaptFromJson(String obj) {
    if (obj == null || obj.isEmpty()) {
      return null;
    }
    return Instant.from(OffsetDateTime.parse(obj));
  }
}
