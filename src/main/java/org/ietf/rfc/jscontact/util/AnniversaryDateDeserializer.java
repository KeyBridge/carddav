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

import jakarta.json.JsonObject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.serializer.DeserializationContext;
import jakarta.json.bind.serializer.JsonbDeserializer;
import jakarta.json.stream.JsonParser;
import java.lang.reflect.Type;
import org.ietf.rfc.jscontact.AbstractJsContactObject;
import org.ietf.rfc.jscontact.PartialDate;
import org.ietf.rfc.jscontact.Timestamp;

/**
 * JSON-B deserializer for RFC 9553 Section 2.8.1 Anniversary {@code date}.
 * <p>
 * Anniversary {@code date} is a union {@code PartialDate|Timestamp} with
 * {@code defaultType: PartialDate}. RFC 9553 Section 1.3.4 requires {@code @type} when the
 * object is not the default type: a Timestamp MUST set {@code "@type": "Timestamp"}; a
 * PartialDate MAY omit {@code @type} (implied {@code PartialDate}) or set it explicitly.
 * <p>
 * Bind this deserializer only on Anniversary {@code date} (for example with
 * {@code @JsonbTypeDeserializer}). It MUST NOT be registered on {@link JsContactJsonb}: a
 * global registration would treat every Card object as a PartialDate. Nested parse uses
 * {@link JsContactJsonb#baseConfig()} so Instant and language-tag adapters still apply without
 * re-entering this deserializer.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AnniversaryDateDeserializer implements JsonbDeserializer<AbstractJsContactObject> {

  /**
   * {@inheritDoc}
   * <p>
   * Consumes the current JSON object and dispatches on {@code @type}. {@code "Timestamp"}
   * becomes {@link Timestamp}; any other value, including an omitted {@code @type}, becomes
   * {@link PartialDate}. Dispatch ignores {@code rtType}. Nested JSON-B is created from
   * {@link JsContactJsonb#baseConfig()}, not the shared pretty-printed instance.
   * @param parser parser positioned at the date object; required, not {@code null}
   * @param ctx JSON-B deserialization context; required by the SPI, unused for nested parse
   * @param rtType declared runtime type ({@link AbstractJsContactObject}); not used for dispatch
   * @return {@link Timestamp} or {@link PartialDate}; never {@code null} when the object is well-formed
   */
  @Override
  public AbstractJsContactObject deserialize(JsonParser parser, DeserializationContext ctx, Type rtType) {
    JsonObject json = parser.getObject();
    // RFC 9553 §2.8.1 defaultType PartialDate; Timestamp MUST set @type (§1.3.4)
    String type = json.getString("@type", "PartialDate");
    Jsonb jsonb = JsonbBuilder.create(JsContactJsonb.baseConfig());
    if ("Timestamp".equals(type)) {
      return jsonb.fromJson(json.toString(), Timestamp.class);
    }
    return jsonb.fromJson(json.toString(), PartialDate.class);
  }
}
