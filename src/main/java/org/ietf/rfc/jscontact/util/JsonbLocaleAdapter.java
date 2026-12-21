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
 * BCP 47 language tag for RFC 9553 language properties.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JsonbLocaleAdapter implements JsonbAdapter<Locale, String> {

  @Override
  public String adaptToJson(Locale obj) {
    return obj == null ? null : obj.toLanguageTag();
  }

  @Override
  public Locale adaptFromJson(String obj) {
    if (obj == null || obj.isEmpty()) {
      return null;
    }
    return Locale.forLanguageTag(obj);
  }
}
