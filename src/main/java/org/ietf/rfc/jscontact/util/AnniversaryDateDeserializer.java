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
 * Anniversary.date: omitted {@code @type} is PartialDate; Timestamp must set it.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AnniversaryDateDeserializer implements JsonbDeserializer<AbstractJsContactObject> {

  @Override
  public AbstractJsContactObject deserialize(JsonParser parser, DeserializationContext ctx, Type rtType) {
    JsonObject json = parser.getObject();
    String type = json.getString("@type", "PartialDate");
    Jsonb jsonb = JsonbBuilder.create(JsContactJsonb.baseConfig());
    if ("Timestamp".equals(type)) {
      return jsonb.fromJson(json.toString(), Timestamp.class);
    }
    return jsonb.fromJson(json.toString(), PartialDate.class);
  }
}
