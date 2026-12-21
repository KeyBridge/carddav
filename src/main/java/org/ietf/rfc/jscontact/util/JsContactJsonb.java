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

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;

/**
 * Shared JSON-B context for JSContact Card and AddressBook.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public final class JsContactJsonb {

  private static final Jsonb INSTANCE = JsonbBuilder.create(config());

  private JsContactJsonb() {
  }

  public static Jsonb jsonb() {
    return INSTANCE;
  }

  public static JsonbConfig baseConfig() {
    return new JsonbConfig()
        .withAdapters(new JsonbUtcDateTimeAdapter(), new JsonbLocaleAdapter(), new JsonbJCardPropAdapter())
        .withNullValues(false);
  }

  private static JsonbConfig config() {
    return baseConfig()
        .withFormatting(true)
        .withAdapters(new JsonbUtcDateTimeAdapter(), new JsonbLocaleAdapter(),
            new JsonbJCardPropAdapter(),
            new JsonbJCardPropListAdapter());
  }
}
