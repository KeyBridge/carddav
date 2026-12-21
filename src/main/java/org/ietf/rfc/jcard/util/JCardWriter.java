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
package org.ietf.rfc.jcard.util;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonWriter;
import jakarta.json.JsonWriterFactory;
import jakarta.json.stream.JsonGenerator;
import java.io.StringWriter;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.ietf.rfc.jscontact.util.JsonbUtcDateTimeAdapter;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.VCardParameter;
import org.ietf.rfc.vcard.VCardProperty;
import org.ietf.rfc.vcard.type.VCardValueType;

/**
 * Write a vCard AST as RFC 7095 jCard JSON.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JCardWriter {

  public String write(VCard card) {
    JsonArrayBuilder root = Json.createArrayBuilder();
    root.add("vcard");
    JsonArrayBuilder props = Json.createArrayBuilder();
    props.add(propArray("version", VCardValueType.TEXT, "4.0"));
    if (card != null) {
      for (VCardProperty p : card.getProperties()) {
        if (p == null || p.getName() == null) {
          continue;
        }
        if ("BEGIN".equalsIgnoreCase(p.getName()) || "END".equalsIgnoreCase(p.getName())
            || "VERSION".equalsIgnoreCase(p.getName())) {
          continue;
        }
        props.add(toArray(p));
      }
    }
    root.add(props);
    Map<String, Object> cfg = new HashMap<>();
    cfg.put(JsonGenerator.PRETTY_PRINTING, Boolean.TRUE);
    JsonWriterFactory factory = Json.createWriterFactory(cfg);
    StringWriter sw = new StringWriter();
    try (JsonWriter writer = factory.createWriter(sw)) {
      writer.writeArray(root.build());
    }
    return sw.toString();
  }

  private static JsonArrayBuilder propArray(String name, String type, String value) {
    JsonArrayBuilder b = Json.createArrayBuilder();
    b.add(name);
    b.add(Json.createObjectBuilder());
    b.add(type);
    b.add(value);
    return b;
  }

  private static JsonArrayBuilder toArray(VCardProperty p) {
    JsonArrayBuilder b = Json.createArrayBuilder();
    String name = p.getName().toLowerCase(Locale.ROOT);
    b.add(name);
    JsonObjectBuilder params = Json.createObjectBuilder();
    if (p.getGroup() != null) {
      params.add("group", p.getGroup());
    }
    for (VCardParameter param : p.getParameters()) {
      if (param.getName() == null || "VALUE".equalsIgnoreCase(param.getName())) {
        continue;
      }
      List<String> values = param.getValues();
      if (values.size() == 1) {
        params.add(param.getName().toLowerCase(Locale.ROOT), values.get(0));
      } else {
        JsonArrayBuilder ab = Json.createArrayBuilder();
        for (String v : values) {
          ab.add(v);
        }
        params.add(param.getName().toLowerCase(Locale.ROOT), ab);
      }
    }
    b.add(params);
    String type = p.getValueType() == null ? VCardValueType.defaultFor(p.getName()) : p.getValueType();
    b.add(type.toLowerCase(Locale.ROOT));
    if (p.getStructuredValues() != null && !p.getStructuredValues().isEmpty()) {
      JsonArrayBuilder outer = Json.createArrayBuilder();
      for (List<String> inner : p.getStructuredValues()) {
        if (inner.size() == 1) {
          outer.add(inner.get(0) == null ? "" : inner.get(0));
        } else {
          JsonArrayBuilder ib = Json.createArrayBuilder();
          for (String s : inner) {
            ib.add(s == null ? "" : s);
          }
          outer.add(ib);
        }
      }
      b.add(outer);
    } else if (p.getTimestampValue() != null) {
      b.add(new JsonbUtcDateTimeAdapter().adaptToJson(p.getTimestampValue()));
    } else if (p.getDateValue() != null) {
      b.add(p.getDateValue().format(DateTimeFormatter.ISO_LOCAL_DATE));
    } else {
      List<String> texts = p.getTextValues();
      if (texts.size() <= 1) {
        b.add(texts.isEmpty() || texts.get(0) == null ? "" : texts.get(0));
      } else {
        for (String t : texts) {
          b.add(t);
        }
      }
    }
    return b;
  }
}
