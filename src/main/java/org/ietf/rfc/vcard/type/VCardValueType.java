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
package org.ietf.rfc.vcard.type;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * RFC 6350 Section 4 VALUE type tokens, plus the default VALUE per property
 * name (Section 5.2).
 * <p>
 * Tokens are {@code String} constants, not an enum, so unknown and extension
 * types survive round-trip on {@link org.ietf.rfc.vcard.VCardProperty#getValueType()}.
 * Section 5.2 lists {@code text}, {@code uri}, {@code date}, {@code time},
 * {@code date-time}, {@code date-and-or-time}, {@code timestamp},
 * {@code boolean}, {@code integer}, {@code float}, {@code utc-offset}, and
 * {@code language-tag}. This class defines constants for the tokens used as
 * property defaults in this library. {@code time}, {@code date-time}, and
 * {@code float} have no constants here; they remain free-form VALUE strings
 * on the property.
 * <p>
 * When the VALUE parameter is omitted, {@link #defaultFor(String)} supplies
 * the type implied by the property name (Section 5.2: predefined formats are
 * used even if VALUE is not explicit). Names not in the table default to
 * {@link #TEXT}. RFC 9554 adds CREATED (timestamp) and SOCIALPROFILE (uri).
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardValueType {

  /**
   * RFC 6350 Section 4.1 {@code text}: human-readable text; {@code \n},
   * {@code \,}, {@code \\} escaping (Section 3.4).
   */
  public static final String TEXT = "text";
  /**
   * RFC 6350 Section 4.2 {@code uri}: a URI as in RFC 3986 Section 3.
   */
  public static final String URI = "uri";
  /**
   * RFC 6350 Section 4.3.5 {@code timestamp}: complete date and time of day
   * (basic format). Mapped to {@link java.time.Instant} on the property.
   */
  public static final String TIMESTAMP = "timestamp";
  /**
   * RFC 6350 Section 4.3.1 {@code date}: calendar date. A complete date is
   * {@link java.time.LocalDate} on the property; truncated forms use
   * {@link org.ietf.rfc.vcard.DateAndOrTime}.
   */
  public static final String DATE = "date";
  /**
   * RFC 6350 Section 4.3.4 {@code date-and-or-time}: DATE-TIME, DATE, or TIME
   * (TIME always preceded by {@code T}). Incomplete values stay
   * {@link org.ietf.rfc.vcard.DateAndOrTime}.
   */
  public static final String DATE_AND_OR_TIME = "date-and-or-time";
  /**
   * RFC 6350 Section 4.5 {@code integer}: signed decimal integer, 64-bit range.
   */
  public static final String INTEGER = "integer";
  /**
   * RFC 6350 Section 4.4 {@code boolean}: {@code TRUE} / {@code FALSE},
   * case-insensitive.
   */
  public static final String BOOLEAN = "boolean";
  /**
   * RFC 6350 Section 4.8 {@code language-tag}: a single RFC 5646 language tag.
   */
  public static final String LANGUAGE_TAG = "language-tag";
  /**
   * RFC 6350 Section 4.7 {@code utc-offset}: signed offset from UTC ({@code +hhmm}).
   */
  public static final String UTC_OFFSET = "utc-offset";
  /**
   * Library sentinel when a type cannot be classified; not an RFC 6350
   * {@code value-type} token.
   */
  public static final String UNKNOWN = "unknown";

  /**
   * Non-TEXT default VALUE per property name (RFC 6350 property sections, plus
   * RFC 9554 CREATED and SOCIALPROFILE).
   * <p>
   * Keys are upper-case names. Properties omitted here default to {@link #TEXT}.
   */
  private static final Map<String, String> DEFAULTS = new HashMap<>();

  static {
    DEFAULTS.put("SOURCE", URI);
    DEFAULTS.put("PHOTO", URI);
    DEFAULTS.put("LOGO", URI);
    DEFAULTS.put("SOUND", URI);
    DEFAULTS.put("URL", URI);
    DEFAULTS.put("FBURL", URI);
    DEFAULTS.put("CALADRURI", URI);
    DEFAULTS.put("CALURI", URI);
    DEFAULTS.put("KEY", URI);
    DEFAULTS.put("IMPP", URI);
    DEFAULTS.put("GEO", URI);
    DEFAULTS.put("MEMBER", URI);
    DEFAULTS.put("RELATED", URI);
    DEFAULTS.put("UID", URI);
    DEFAULTS.put("CONTACT-URI", URI);
    DEFAULTS.put("ORG-DIRECTORY", URI);
    DEFAULTS.put("SOCIALPROFILE", URI);
    DEFAULTS.put("REV", TIMESTAMP);
    DEFAULTS.put("CREATED", TIMESTAMP);
    DEFAULTS.put("BDAY", DATE_AND_OR_TIME);
    DEFAULTS.put("ANNIVERSARY", DATE_AND_OR_TIME);
    DEFAULTS.put("DEATHDATE", DATE_AND_OR_TIME);
    DEFAULTS.put("LANG", LANGUAGE_TAG);
    DEFAULTS.put("LANGUAGE", LANGUAGE_TAG);
    DEFAULTS.put("TZ", TEXT);
  }

  /**
   * Not instantiable.
   */
  private VCardValueType() {
  }

  /**
   * Default VALUE type for a property name when the VALUE parameter is absent
   * (RFC 6350 Section 5.2).
   * <p>
   * Lookup is case-insensitive. Unknown names, and {@code null}, yield
   * {@link #TEXT}. TZ is explicitly TEXT (Section 6.5.1 default; URI and
   * utc-offset are VALUE overrides).
   * @param propertyName vCard property name; {@code null} yields {@link #TEXT}
   * @return RFC 6350 Section 4 token; never {@code null}
   */
  public static String defaultFor(String propertyName) {
    if (propertyName == null) {
      return TEXT;
    }
    // RFC 6350 §3.3: property names are case-insensitive
    String found = DEFAULTS.get(propertyName.toUpperCase(Locale.ROOT));
    return found != null ? found : TEXT;
  }
}
