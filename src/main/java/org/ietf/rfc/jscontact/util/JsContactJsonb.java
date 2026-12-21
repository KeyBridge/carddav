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
 * Shared JSON-B configuration for RFC 9553 Card documents.
 * <p>
 * {@link CardReader} and {@link CardWriter} are the public I/O surface; this type holds the
 * jakarta.json.bind {@link Jsonb} and {@link JsonbConfig} they share. Adapters on the config
 * map RFC 9553 Section 1.4.5 UTCDateTime to {@link java.time.Instant}, RFC 9553 Section 2.1.5
 * language (RFC 5646) to {@link java.util.Locale}, and RFC 9555 Section 2.15.1
 * {@code vCardProps} / JCardProp to RFC 7095 property arrays. JSON {@code null} values are
 * omitted so unset Card fields stay off the wire. Property access is fields, not
 * getters, because map getters allocate empty collections and would emit empty
 * JSON objects the RFC omits.
 * <p>
 * {@link AnniversaryDateDeserializer} is not registered here. It is scoped to Anniversary
 * {@code date} only; a global registration would treat every Card as a PartialDate.
 * <p>
 * Tests exercise this API with Eclipse Yasson. Callers depend on jakarta.json.bind, not on a
 * named provider.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public final class JsContactJsonb {

  /**
   * Process-wide {@link Jsonb} from {@link #config()}: UTCDateTime, language-tag, JCardProp,
   * and {@code vCardProps} list adapters, pretty-printed, omitting JSON nulls. Reuse this
   * instance; do not build a new {@link Jsonb} per Card.
   */
  private static final Jsonb INSTANCE = JsonbBuilder.create(config());

  /**
   * Not instantiable; the shared {@link Jsonb} is obtained from {@link #jsonb()}.
   */
  private JsContactJsonb() {
  }

  /**
   * Shared {@link Jsonb} for Card JSON. Thread-safe to reuse across readers and writers.
   * @return the process-wide instance; never {@code null}
   */
  public static Jsonb jsonb() {
    return INSTANCE;
  }

  /**
   * Adapter set without pretty-print or the {@code vCardProps} list adapter.
   * <p>
   * Registers {@link JsonbUtcDateTimeAdapter}, {@link JsonbLocaleAdapter}, and
   * {@link JsonbJCardPropAdapter}, and omits JSON nulls. Used for nested JSON-B (for example
   * {@link AnniversaryDateDeserializer}) so Instant and language-tag rules still apply without
   * the shared pretty-printed instance or a global anniversary-date deserializer.
   * @return a new {@link JsonbConfig}; never {@code null}, not the live {@link #jsonb()} config
   */
  public static JsonbConfig baseConfig() {
    return new JsonbConfig()
        .withAdapters(new JsonbUtcDateTimeAdapter(), new JsonbLocaleAdapter(), new JsonbJCardPropAdapter())
        .withNullValues(false)
        // fields not getters — map getters allocate empty collections
        .withPropertyVisibilityStrategy(new JsContactFieldVisibility());
  }

  /**
   * {@link #baseConfig()} plus pretty-print and {@link JsonbJCardPropListAdapter} for Card
   * {@code vCardProps}. Builds {@link #INSTANCE}.
   * @return a new {@link JsonbConfig}; never {@code null}
   */
  private static JsonbConfig config() {
    return baseConfig()
        .withFormatting(true)
        .withAdapters(new JsonbUtcDateTimeAdapter(), new JsonbLocaleAdapter(),
            new JsonbJCardPropAdapter(),
            new JsonbJCardPropListAdapter());
  }
}
