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
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;

/**
 * RFC 3339 UTC date-time spelling used on vCard TIMESTAMP and jCard timestamp
 * values.
 * <p>
 * Letters uppercase, offset {@code Z}, fractional seconds only when non-zero
 * and without trailing zeros. Lives here so vCard/jCard codecs do not depend
 * on JSContact JSON-B adapters.
 *
 * @author Key Bridge
 * @since v2.0.0 created 2026-12-23
 */
public final class UtcDateTimeFormat {

  private static final DateTimeFormatter FMT = new DateTimeFormatterBuilder()
      .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
      .optionalStart()
      .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
      .optionalEnd()
      .appendLiteral('Z')
      .toFormatter();

  private UtcDateTimeFormat() {
  }

  /**
   * Format an instant as uppercase UTC with offset {@code Z}.
   *
   * @param instant value; {@code null} yields {@code null}
   * @return RFC 3339 UTC string, or {@code null}
   */
  public static String format(Instant instant) {
    if (instant == null) {
      return null;
    }
    OffsetDateTime odt = instant.atOffset(ZoneOffset.UTC);
    String formatted = FMT.format(odt);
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
}
