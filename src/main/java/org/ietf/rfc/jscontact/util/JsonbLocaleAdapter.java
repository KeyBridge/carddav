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
import java.util.Locale;

/**
 * JSON-B adapter for RFC 9553 Section 2.1.5 {@code language} as an RFC 5646 language tag.
 * <p>
 * Card {@code language} is an optional String on the wire: the language tag that best
 * describes text in the Card, optionally including script. In memory that tag is a
 * {@link Locale}. Write uses {@link Locale#toLanguageTag()}; read uses
 * {@link Locale#forLanguageTag(String)}. A {@code null} Locale or a {@code null}/empty tag
 * maps to JSON {@code null} / a {@code null} Locale so an unset language stays off the Card.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JsonbLocaleAdapter implements JsonbAdapter<Locale, String> {

  /**
   * {@inheritDoc}
   * <p>
   * Emits the RFC 5646 / BCP 47 language tag. {@code null} becomes JSON {@code null}.
   * @param obj Locale to encode; {@code null} yields {@code null}
   * @return language tag, or {@code null} when {@code obj} is {@code null}
   */
  @Override
  public String adaptToJson(Locale obj) {
    return obj == null ? null : obj.toLanguageTag();
  }

  /**
   * {@inheritDoc}
   * <p>
   * Parses an RFC 5646 language tag. {@code null} or empty becomes {@code null}; this method
   * does not throw on an ill-formed tag ({@link Locale#forLanguageTag(String)} is lenient).
   * @param obj language tag; {@code null} or empty yields {@code null}
   * @return Locale for the tag, or {@code null} when {@code obj} is {@code null} or empty
   */
  @Override
  public Locale adaptFromJson(String obj) {
    if (obj == null || obj.isEmpty()) {
      return null;
    }
    return Locale.forLanguageTag(obj);
  }
}
