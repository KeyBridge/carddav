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
 * Writes a vCard {@link VCard} AST as RFC 7095 jCard JSON.
 * <p>
 * This is RFC 7095 Section 3 converting vCard to jCard, applied to the
 * in-memory AST rather than unfolded vCard text. The writer does not own a
 * contact model of its own. JSContact conversion, if needed, is
 * {@link org.ietf.rfc.convert.CardConverter} before this write.
 * <p>
 * The document is {@code ["vcard", [ properties… ]]} (RFC 7095 §3.2). VERSION
 * is always the first property and always {@code 4.0} (RFC 7095 §3.3.1.1).
 * BEGIN, END, and VERSION entries on the AST are not written as properties
 * (RFC 7095 §3.2, §3.3.1.1). Property names and value types are lowercase
 * (RFC 7095 §3.3). The property group becomes a {@code group} parameter
 * (RFC 7095 §3.3.1.2). VALUE is the third array element, not a parameter
 * (RFC 7095 §3.4.1). Structured values are nested arrays (RFC 7095 §3.3.1.3).
 * The JSON is pretty-printed.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JCardWriter {

  /**
   * Serialize a {@link VCard} as a jCard JSON document (RFC 7095 §3).
   * <p>
   * A {@code null} card still yields {@code ["vcard", [["version", {}, "text",
   * "4.0"]]]} so the document remains a valid jCard object with the mandatory
   * VERSION (RFC 7095 §3.3.1.1).
   *
   * @param card source AST; {@code null} is treated as an empty property list
   * @return pretty-printed jCard JSON; never {@code null}
   */
  public String write(VCard card) {
    JsonArrayBuilder root = Json.createArrayBuilder();
    root.add("vcard");
    JsonArrayBuilder props = Json.createArrayBuilder();
    // RFC 7095 §3.3.1.1: VERSION MUST be the first property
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

  /**
   * Build a four-element property array with empty parameters (RFC 7095
   * §3.3).
   * <p>
   * Used for the synthetic VERSION property.
   *
   * @param name  lowercase property name; never {@code null}
   * @param type  lowercase value type; never {@code null}
   * @param value single TEXT value; never {@code null}
   * @return a builder for {@code [name, {}, type, value]}
   */
  private static JsonArrayBuilder propArray(String name, String type, String value) {
    JsonArrayBuilder b = Json.createArrayBuilder();
    b.add(name);
    b.add(Json.createObjectBuilder());
    b.add(type);
    b.add(value);
    return b;
  }

  /**
   * Encode one AST property as a jCard property array (RFC 7095 §3.3, §3.4,
   * §3.3.1.2, §3.3.1.3).
   * <p>
   * The name is lowercased. Group is a {@code group} parameter. VALUE
   * parameters are omitted (RFC 7095 §3.4.1); the type identifier is the
   * third element, defaulting via {@link VCardValueType#defaultFor(String)}
   * when the AST has no type. A single-valued structured component is a JSON
   * string; a multi-valued component is a nested array. TIMESTAMP uses the
   * RFC 9553 UTCDateTime adapter; DATE uses ISO-8601 local date. Multi-valued
   * TEXT appends extra array elements (RFC 7095 §3.3).
   *
   * @param p source property with a non-null name; never {@code null}
   * @return a builder for the property array
   */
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
