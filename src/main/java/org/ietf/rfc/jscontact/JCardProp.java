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
package org.ietf.rfc.jscontact;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * One jCard-encoded vCard property stored on {@link Card#getVCardProps()}
 * (RFC 9555 Section 2.15.1).
 * <p>
 * RFC 9555 {@code vCardProps} is {@code JCardProp[]}: vCard properties set on
 * the vCard represented by the Card for which no IANA-registered JSContact
 * property is defined. The JCardProp type is a jCard property as in RFC 7095
 * Section 3.3, a JSON array {@code [name, params, type, ...values]}. This
 * type is not a JSContact object and has no {@code @type}.
 * <p>
 * Example (RFC 9555 Figure 45): {@code ["x-foo", {"x-bar":"Hello",
 * "group":"item1"}, "unknown", "World!"]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JCardProp {

  /**
   * jCard property name (RFC 7095 Section 3.3; RFC 9555 Section 2.15.1). First
   * array element; typically lowercase.
   */
  private String name;
  /**
   * jCard parameters object (RFC 7095 Section 3.3). Second array element.
   * Values are {@link String} or {@code String[]} ({@code List&lt;String&gt;}
   * in this graph). The {@code group} member, when present, is the
   * vCard property group.
   */
  private Map<String, Object> parameters = new LinkedHashMap<>();
  /**
   * jCard value type (RFC 7095 Section 3.3). Third array element, e.g.
   * {@code text}, {@code uri}, {@code unknown}.
   */
  private String valueType;
  /**
   * Remaining jCard array elements after the type (RFC 7095 Section 3.3). One
   * or more property values; structured values may themselves be arrays.
   */
  private List<Object> values = new ArrayList<>();

  /**
   * Default no-arg constructor. Leaves {@code name} and {@code valueType}
   * unset; {@code parameters} and {@code values} start empty, not null.
   */
  public JCardProp() {
  }

  /**
   * Constructs a property with a single value (RFC 9555 Section 2.15.1).
   *
   * @param name       jCard property name; {@code null} leaves name unset
   * @param parameters parameter object; {@code null} becomes an empty
   *                   {@link LinkedHashMap} owned by this instance
   * @param valueType  jCard type token; {@code null} leaves type unset
   * @param value      first value; omitted from {@code values} when
   *                   {@code null}
   */
  public JCardProp(String name, Map<String, Object> parameters, String valueType, Object value) {
    this.name = name;
    this.parameters = parameters != null ? parameters : new LinkedHashMap<>();
    this.valueType = valueType;
    this.values = new ArrayList<>();
    if (value != null) {
      this.values.add(value);
    }
  }

  /**
   * Appends a jCard value (RFC 7095 Section 3.3 remaining array elements).
   *
   * @param value next value; {@code null} is stored as a null list element
   */
  public void addValue(Object value) {
    getValues().add(value);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the jCard property name (RFC 9555 Section 2.15.1).
   *
   * @return property name; {@code null} if unset
   */
  public String getName() {
    return name;
  }

  /**
   * Replaces the jCard property name (RFC 9555 Section 2.15.1).
   *
   * @param name property name; {@code null} clears the field
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Returns the jCard parameters object (RFC 9555 Section 2.15.1).
   *
   * @return mutable map of parameter name to {@link String} or
   *         {@code List&lt;String&gt;}; never null
   */
  public Map<String, Object> getParameters() {
    // empty not null — callers mutate
    if (parameters == null) {
      parameters = new LinkedHashMap<>();
    }
    return parameters;
  }

  /**
   * Replaces the jCard parameters object (RFC 9555 Section 2.15.1).
   *
   * @param parameters replacement map; {@code null} leaves the field null
   *                   until the next getter allocates an empty map
   */
  public void setParameters(Map<String, Object> parameters) {
    this.parameters = parameters;
  }

  /**
   * Returns the jCard value type (RFC 9555 Section 2.15.1).
   *
   * @return type token such as {@code text} or {@code unknown}; {@code null}
   *         if unset
   */
  public String getValueType() {
    return valueType;
  }

  /**
   * Replaces the jCard value type (RFC 9555 Section 2.15.1).
   *
   * @param valueType type token; {@code null} clears the field
   */
  public void setValueType(String valueType) {
    this.valueType = valueType;
  }

  /**
   * Returns the jCard property values (RFC 9555 Section 2.15.1).
   *
   * @return mutable list of remaining array elements; never null
   */
  public List<Object> getValues() {
    // empty not null — callers mutate
    if (values == null) {
      values = new ArrayList<>();
    }
    return values;
  }

  /**
   * Replaces the jCard property values (RFC 9555 Section 2.15.1).
   *
   * @param values replacement list; {@code null} leaves the field null until
   *               the next getter allocates an empty list
   */
  public void setValues(List<Object> values) {
    this.values = values;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Compares {@code name}, {@code parameters}, {@code valueType},
   * and {@code values}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when {@code obj} is the same class and those four
   *         fields are equal
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    JCardProp other = (JCardProp) obj;
    return Objects.equals(name, other.name)
        && Objects.equals(parameters, other.parameters)
        && Objects.equals(valueType, other.valueType)
        && Objects.equals(values, other.values);
  }

  /**
   * {@inheritDoc} Hashes {@code name}, {@code parameters}, {@code valueType},
   * and {@code values}.
   *
   * @return hash of the four tuple fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(name, parameters, valueType, values);
  }
}
