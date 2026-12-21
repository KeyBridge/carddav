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
 * RFC 6350 VALUE types and default VALUE per property name.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardValueType {

  public static final String TEXT = "text";
  public static final String URI = "uri";
  public static final String TIMESTAMP = "timestamp";
  public static final String DATE = "date";
  public static final String DATE_AND_OR_TIME = "date-and-or-time";
  public static final String INTEGER = "integer";
  public static final String BOOLEAN = "boolean";
  public static final String LANGUAGE_TAG = "language-tag";
  public static final String UTC_OFFSET = "utc-offset";
  public static final String UNKNOWN = "unknown";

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

  private VCardValueType() {
  }

  public static String defaultFor(String propertyName) {
    if (propertyName == null) {
      return TEXT;
    }
    String found = DEFAULTS.get(propertyName.toUpperCase(Locale.ROOT));
    return found != null ? found : TEXT;
  }
}
