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
import jakarta.json.bind.adapter.JsonbAdapter;
import java.util.ArrayList;
import java.util.List;
import org.ietf.rfc.jscontact.JCardProp;

/**
 * JSON-B adapter for RFC 9555 Section 2.15.1 {@code vCardProps}: a JSON array of JCardProp
 * values.
 * <p>
 * Card {@code vCardProps} is optional {@code JCardProp[]} on the wire — a JSON array whose
 * elements are RFC 7095 Section 3.3 property arrays. In memory that is a {@link List} of
 * {@link JCardProp}.
 * Each element is delegated to {@link JsonbJCardPropAdapter}. A {@code null} or empty list
 * serializes as JSON {@code null} (omitted when the shared config drops nulls). A {@code null}
 * JSON array deserializes to an empty list, never {@code null}.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JsonbJCardPropListAdapter implements JsonbAdapter<List<JCardProp>, JsonArray> {

  /**
   * Per-element RFC 7095 property-array adapter used for each {@code vCardProps} entry.
   */
  private final JsonbJCardPropAdapter item = new JsonbJCardPropAdapter();

  /**
   * {@inheritDoc}
   * <p>
   * Writes a JSON array of jCard property arrays. {@code null} or empty becomes JSON
   * {@code null} so an unset {@code vCardProps} stays off the Card.
   * @param obj {@code vCardProps} list; {@code null} or empty yields JSON {@code null}
   * @return JSON array of property arrays, or {@code null} when {@code obj} is {@code null} or empty
   */
  @Override
  public JsonArray adaptToJson(List<JCardProp> obj) {
    if (obj == null || obj.isEmpty()) {
      return null;
    }
    JsonArrayBuilder builder = Json.createArrayBuilder();
    for (JCardProp prop : obj) {
      builder.add(item.adaptToJson(prop));
    }
    return builder.build();
  }

  /**
   * {@inheritDoc}
   * <p>
   * Reads a JSON array of jCard property arrays into a new {@link ArrayList}. A {@code null}
   * JSON array becomes an empty list, not {@code null}.
   * @param array JSON array of JCardProp arrays; {@code null} yields an empty list
   * @return mutable list of properties; never {@code null}
   */
  @Override
  public List<JCardProp> adaptFromJson(JsonArray array) {
    List<JCardProp> list = new ArrayList<>();
    if (array == null) {
      return list;
    }
    for (int i = 0; i < array.size(); i++) {
      list.add(item.adaptFromJson(array.getJsonArray(i)));
    }
    return list;
  }
}
