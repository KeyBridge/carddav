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
 * Read RFC 7095 jCard JSON into a vCard AST.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JCardReader {

  public VCard read(String json) {
    try (JsonReader reader = Json.createReader(new StringReader(json))) {
      JsonArray root = reader.readArray();
      return readArray(root);
    }
  }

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
        continue;
      }
      card.addProperty(p);
    }
    return card;
  }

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
