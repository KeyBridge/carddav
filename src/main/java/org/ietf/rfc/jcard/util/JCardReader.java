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
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import java.io.StringReader;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.VCardParameter;
import org.ietf.rfc.vcard.VCardProperty;
import org.ietf.rfc.vcard.type.VCardValueType;

/**
 * Reads RFC 7095 jCard JSON into the vCard {@link VCard} AST.
 * <p>
 * This is the reverse of {@link JCardWriter}: RFC 7095 Section 4 converting
 * jCard into vCard, applied to the in-memory AST rather than vCard text. The
 * reader does not own a contact model of its own. JSContact conversion, if
 * needed, is {@link org.ietf.rfc.convert.CardConverter} after this parse.
 * <p>
 * The root JSON value is a jCard object: {@code ["vcard", [ properties… ]]}
 * (RFC 7095 §3.2). Each property array is name, parameters object, type,
 * then values (RFC 7095 §3.3). The {@code group} parameter becomes
 * {@link VCardProperty#setGroup(String)} (RFC 7095 §3.3.1.2). Structured
 * values become nested lists (RFC 7095 §3.3.1.3). VERSION is consumed and
 * not stored on the AST (RFC 7095 §3.3.1.1); writers always emit VERSION
 * {@code 4.0} as the first property.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JCardReader {

  /**
   * Parse a jCard JSON document into a {@link VCard}.
   * <p>
   * The document must be a JSON array (RFC 7095 §3.2). Jakarta JSON-P
   * exceptions propagate as runtime failures; this method does not wrap them.
   *
   * @param json complete jCard document; never {@code null}. A truncated or
   *             non-array document yields an empty {@link VCard} after
   *             {@link #readArray(JsonArray)}
   * @return the AST; never {@code null}
   */
  public VCard read(String json) {
    try (JsonReader reader = Json.createReader(new StringReader(json))) {
      JsonArray root = reader.readArray();
      return readArray(root);
    }
  }

  /**
   * Parse an already-decoded jCard array {@code ["vcard", [ properties… ]]}
   * (RFC 7095 §3.2, §3.3).
   * <p>
   * A {@code null} root or an array shorter than two elements yields an empty
   * {@link VCard}. Non-array property entries are skipped. VERSION properties
   * are skipped so they do not appear on the AST (RFC 7095 §3.3.1.1).
   *
   * @param root jCard object array; {@code null} or too short yields an empty
   *             VCard
   * @return the AST; never {@code null}
   */
  public VCard readArray(JsonArray root) {
    VCard card = new VCard();
    if (root == null || root.size() < 2) {
      return card;
    }
    JsonArray props = root.getJsonArray(1);
    for (JsonValue v : props) {
      if (v.getValueType() != JsonValue.ValueType.ARRAY) {
        continue;
      }
      VCardProperty p = readProp(v.asJsonArray());
      if (p == null || p.getName() == null) {
        continue;
      }
      if ("version".equalsIgnoreCase(p.getName())) {
        // RFC 7095 §3.3.1.1: VERSION is mandatory in jCard, not stored on the AST
        continue;
      }
      card.addProperty(p);
    }
    return card;
  }

  /**
   * Decode one property array into a {@link VCardProperty} (RFC 7095 §3.3,
   * §3.4, §3.3.1.2, §3.3.1.3).
   * <p>
   * Element 0 is the name. Element 1 is the parameters object: {@code group}
   * becomes the property group; other keys become {@link VCardParameter}
   * entries, with JSON arrays as multi-valued parameters (RFC 7095 §3.4.2).
   * Element 2 is the value type. Remaining elements are values: a nested array
   * is a structured value; TIMESTAMP and DATE use {@link Instant} and
   * {@link LocalDate}; otherwise values are TEXT (including extra elements for
   * multi-valued properties, RFC 7095 §3.3).
   *
   * @param arr property array; never {@code null}
   * @return the property, or {@code null} when the array has fewer than three
   *         elements
   */
  private static VCardProperty readProp(JsonArray arr) {
    if (arr.size() < 3) {
      return null;
    }
    VCardProperty p = new VCardProperty();
    p.setName(arr.getString(0));
    JsonObject params = arr.getJsonObject(1);
    for (String key : params.keySet()) {
      if ("group".equalsIgnoreCase(key)) {
        p.setGroup(params.getString(key));
        continue;
      }
      VCardParameter param = new VCardParameter();
      param.setName(key);
      JsonValue val = params.get(key);
      if (val.getValueType() == JsonValue.ValueType.ARRAY) {
        for (JsonValue item : val.asJsonArray()) {
          param.addValue(asString(item));
        }
      } else {
        param.addValue(asString(val));
      }
      p.addParameter(param);
    }
    String type = arr.getString(2);
    p.setValueType(type);
    if (arr.size() < 4) {
      return p;
    }
    JsonValue value = arr.get(3);
    if (value.getValueType() == JsonValue.ValueType.ARRAY) {
      List<List<String>> structured = new ArrayList<>();
      for (JsonValue c : value.asJsonArray()) {
        List<String> inner = new ArrayList<>();
        if (c.getValueType() == JsonValue.ValueType.ARRAY) {
          for (JsonValue i : c.asJsonArray()) {
            inner.add(asString(i));
          }
        } else {
          inner.add(asString(c));
        }
        structured.add(inner);
      }
      p.setStructuredValues(structured);
    } else if (VCardValueType.TIMESTAMP.equalsIgnoreCase(type)) {
      p.setTimestampValue(Instant.parse(asString(value)));
    } else if (VCardValueType.DATE.equalsIgnoreCase(type)) {
      p.setDateValue(LocalDate.parse(asString(value)));
    } else {
      List<String> texts = new ArrayList<>();
      texts.add(asString(value));
      for (int i = 4; i < arr.size(); i++) {
        texts.add(asString(arr.get(i)));
      }
      p.setTextValues(texts);
    }
    return p;
  }

  /**
   * Coerce a JSON value to a Java string for vCard TEXT / parameter storage.
   * <p>
   * JSON null becomes the empty string (RFC 7095 §3.3.1.3 uses empty strings
   * for missing structured components). JSON strings are unwrapped; other
   * types use {@link JsonValue#toString()}.
   *
   * @param v JSON value; {@code null} or JSON null yields {@code ""}
   * @return a string; never {@code null}
   */
  private static String asString(JsonValue v) {
    if (v == null || v.getValueType() == JsonValue.ValueType.NULL) {
      return "";
    }
    if (v.getValueType() == JsonValue.ValueType.STRING) {
      return ((JsonString) v).getString();
    }
    return v.toString();
  }
}
