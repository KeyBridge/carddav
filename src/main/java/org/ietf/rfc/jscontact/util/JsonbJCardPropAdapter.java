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
 * RFC 7095 property array: [name, params, type, ...values].
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JsonbJCardPropAdapter implements JsonbAdapter<JCardProp, JsonArray> {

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

  private static Map<String, Object> jsonToParams(JsonObject obj) {
    Map<String, Object> map = new LinkedHashMap<>();
    for (String key : obj.keySet()) {
      map.put(key, jsonToJava(obj.get(key)));
    }
    return map;
  }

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
