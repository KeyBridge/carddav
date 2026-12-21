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

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import jakarta.json.bind.adapter.JsonbAdapter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.ietf.rfc.jscontact.JCardProp;

/**
 * JSON-B adapter for one RFC 9555 Section 2.15.1 JCardProp as a RFC 7095 Section 3.3 property
 * array.
 * <p>
 * RFC 9555 stores unmapped vCard properties on Card {@code vCardProps} as {@code JCardProp[]}.
 * Each JCardProp is a jCard-encoded vCard property: JSON array
 * {@code [name, params, type, ...values]}. In memory that array is {@link JCardProp}
 * (name, parameters map, value type, value list). Parameters are a JSON object whose values
 * are String or String[] (RFC 9555 Section 2.15.2 shape, also used here for the params slot).
 * <p>
 * A {@code null} name serializes as {@code ""}. A {@code null} value type serializes as
 * {@code "unknown"} (jCard's type when the vCard VALUE is not a known token). An empty or
 * {@code null} JSON array deserializes to {@code null}.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JsonbJCardPropAdapter implements JsonbAdapter<JCardProp, JsonArray> {

  /**
   * {@inheritDoc}
   * <p>
   * Writes {@code [name, params, type, ...values]}. {@code null} becomes JSON {@code null}.
   * Missing name becomes {@code ""}; missing value type becomes {@code "unknown"}; missing
   * parameters become an empty JSON object. Each subsequent value is a JSON string, nested
   * array, or JSON {@code null}.
   * @param obj property to encode; {@code null} is encoded as JSON {@code null}
   * @return jCard property array, or {@code null} when {@code obj} is {@code null}
   */
  @Override
  public JsonArray adaptToJson(JCardProp obj) {
    if (obj == null) {
      return null;
    }
    JsonArrayBuilder builder = Json.createArrayBuilder();
    builder.add(obj.getName() == null ? "" : obj.getName());
    builder.add(paramsToJson(obj.getParameters()));
    builder.add(obj.getValueType() == null ? "unknown" : obj.getValueType());
    for (Object value : obj.getValues()) {
      addValue(builder, value);
    }
    return builder.build();
  }

  /**
   * {@inheritDoc}
   * <p>
   * Reads {@code [name, params, type, ...values]}. Index 0 is the property name; index 1 is
   * the parameters object when present and a JSON object; index 2 is the jCard value type;
   * index 3 and later are values (string, array, object, or JSON {@code null}). A {@code null}
   * or empty array becomes {@code null}.
   * @param array jCard property array; {@code null} or empty yields {@code null}
   * @return populated {@link JCardProp}, or {@code null} when {@code array} is {@code null} or empty
   */
  @Override
  public JCardProp adaptFromJson(JsonArray array) {
    if (array == null || array.isEmpty()) {
      return null;
    }
    JCardProp prop = new JCardProp();
    prop.setName(array.getString(0));
    if (array.size() > 1 && array.get(1).getValueType() == JsonValue.ValueType.OBJECT) {
      prop.setParameters(jsonToParams(array.getJsonObject(1)));
    }
    if (array.size() > 2) {
      prop.setValueType(array.getString(2));
    }
    List<Object> values = new ArrayList<>();
    for (int i = 3; i < array.size(); i++) {
      values.add(jsonToJava(array.get(i)));
    }
    prop.setValues(values);
    return prop;
  }

  /**
   * Encodes the jCard parameters object (RFC 7095 Section 3.3 second array slot).
   * @param params vCard parameters; {@code null} becomes an empty JSON object
   * @return JSON object; never {@code null}
   */
  private static JsonObject paramsToJson(Map<String, Object> params) {
    JsonObjectBuilder builder = Json.createObjectBuilder();
    if (params == null) {
      return builder.build();
    }
    for (Map.Entry<String, Object> e : params.entrySet()) {
      Object v = e.getValue();
      if (v instanceof List) {
        JsonArrayBuilder ab = Json.createArrayBuilder();
        for (Object item : (List<?>) v) {
          ab.add(String.valueOf(item));
        }
        builder.add(e.getKey(), ab);
      } else if (v != null) {
        builder.add(e.getKey(), String.valueOf(v));
      }
    }
    return builder.build();
  }

  /**
   * Decodes a jCard parameters object into a map that preserves JSON member order.
   * @param obj JSON parameters object; required, not {@code null}
   * @return new map; never {@code null}, empty when {@code obj} has no members
   */
  private static Map<String, Object> jsonToParams(JsonObject obj) {
    Map<String, Object> map = new LinkedHashMap<>();
    for (String key : obj.keySet()) {
      map.put(key, jsonToJava(obj.get(key)));
    }
    return map;
  }

  /**
   * Appends one jCard value: JSON {@code null}, nested array, or {@code String.valueOf} token.
   * @param builder destination array; required, not {@code null}
   * @param value property value; {@code null}, {@link List}, or other scalar
   */
  private static void addValue(JsonArrayBuilder builder, Object value) {
    if (value == null) {
      builder.addNull();
    } else if (value instanceof List) {
      JsonArrayBuilder ab = Json.createArrayBuilder();
      for (Object item : (List<?>) value) {
        addValue(ab, item);
      }
      builder.add(ab);
    } else {
      builder.add(String.valueOf(value));
    }
  }

  /**
   * Converts a JSON-P value to the Java form stored on {@link JCardProp}.
   * JSON {@code null} becomes {@code null}; strings stay strings; arrays become
   * {@link List}; objects become parameter maps; numbers and booleans become
   * {@code JsonValue.toString()}.
   * @param value JSON-P node; {@code null} or JSON null become {@code null}
   * @return Java {@link String}, {@link List}, {@link Map}, or stringified scalar; may be {@code null}
   */
  private static Object jsonToJava(JsonValue value) {
    if (value == null || value.getValueType() == JsonValue.ValueType.NULL) {
      return null;
    }
    if (value.getValueType() == JsonValue.ValueType.STRING) {
      return ((JsonString) value).getString();
    }
    if (value.getValueType() == JsonValue.ValueType.ARRAY) {
      List<Object> list = new ArrayList<>();
      for (JsonValue v : value.asJsonArray()) {
        list.add(jsonToJava(v));
      }
      return list;
    }
    if (value.getValueType() == JsonValue.ValueType.OBJECT) {
      return jsonToParams(value.asJsonObject());
    }
    return value.toString();
  }
}
