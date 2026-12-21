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

import jakarta.json.bind.annotation.JsonbProperty;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Shared JSContact object members: RFC 9553 Section 1.3.4 {@code @type} plus
 * RFC 9555 Section 2.15.2 {@code vCardParams} and Section 2.15.3
 * {@code vCardName}.
 * <p>
 * Every JSContact object has a unique type name registered in the IANA
 * JSContact Types registry. {@code @type} is a string that MUST match that
 * type name. JSON-B maps the Java field {@code type} to the wire name
 * {@code @type}. Concrete subclasses set {@code @type} in their constructors
 * to the JSContact type name.
 * <p>
 * RFC 9555 conversion escape hatches live here so every nested object that
 * conversion can touch may keep unmapped vCard parameters and the original
 * vCard property name. {@code vCardProps} is Card-only (RFC 9555 Section
 * 2.15.1) and is not declared here.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public abstract class AbstractJsContactObject {

  /**
   * JSContact type name (RFC 9553 Section 1.3.4). JSON-B property
   * {@code @type}. MUST match the IANA-registered type of this object when
   * set. May be omitted on the wire when implied by the parent property.
   */
  @JsonbProperty("@type")
  protected String type;

  /**
   * vCard parameters on the property this object converted from (RFC 9555
   * Section 2.15.2). Optional. JSON object of vCard property parameters as in
   * RFC 7095 Section 3.3. Values are {@link String} or {@code String[]}
   * ({@code List&lt;String&gt;} in this graph).
   */
  @JsonbProperty("vCardParams")
  protected Map<String, Object> vCardParams;

  /**
   * Original vCard property name when several vCard properties convert to one
   * JSContact type (RFC 9555 Section 2.15.3). Optional. Case-insensitive;
   * MUST match the {@code name} ABNF in RFC 6350 Section 3.3 when set.
   */
  @JsonbProperty("vCardName")
  protected String vCardName;

  /**
   * Default no-arg constructor. Does not set {@code @type}; subclasses that
   * represent a concrete JSContact type must pass the type name to
   * {@link #AbstractJsContactObject(String)}.
   */
  protected AbstractJsContactObject() {
  }

  /**
   * Sets {@code @type} to the given JSContact type name (RFC 9553 Section
   * 1.3.4).
   *
   * @param type IANA JSContact type name written as {@code @type}; {@code null}
   *             leaves {@code @type} unset
   */
  protected AbstractJsContactObject(String type) {
    this.type = type;
  }

  /**
   * Puts a vCard parameter that JSON-B should round-trip as a string or array
   * (RFC 9555 Section 2.15.2). Allocates the map if it is null.
   *
   * @param name  vCard parameter name; {@code null} is allowed as a map key
   * @param value {@link String} or {@code List&lt;String&gt;};
   *              {@code null} stores a null map value
   */
  public void putVCardParam(String name, Object value) {
    if (vCardParams == null) {
      vCardParams = new LinkedHashMap<>();
    }
    vCardParams.put(name, value);
  }

  /**
   * True when {@code map} is non-null and non-empty. Does not allocate.
   *
   * @param map field value; may be null
   * @return true when the map has entries
   */
  protected static boolean assigned(Map<?, ?> map) {
    return map != null && !map.isEmpty();
  }

  /**
   * True when {@code values} is non-null and non-empty. Does not allocate.
   *
   * @param values field value; may be null
   * @return true when the collection has entries
   */
  protected static boolean assigned(Collection<?> values) {
    return values != null && !values.isEmpty();
  }

  /**
   * True when {@code vCardParams} is non-null and non-empty. Does not allocate.
   *
   * @return true when unmapped vCard parameters are present
   */
  public boolean hasVCardParams() {
    return assigned(vCardParams);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns {@code @type} (RFC 9553 Section 1.3.4).
   *
   * @return JSContact type name; {@code null} if this instance was constructed
   *         without a type
   */
  public String getType() {
    return type;
  }

  /**
   * Replaces {@code @type} (RFC 9553 Section 1.3.4).
   *
   * @param type JSContact type name; {@code null} clears the field
   */
  public void setType(String type) {
    this.type = type;
  }

  /**
   * Returns {@code vCardParams} (RFC 9555 Section 2.15.2).
   *
   * @return mutable map of parameter name to {@link String} or
   *         {@code List&lt;String&gt;}; never null
   */
  @JsonbProperty("vCardParams")
  public Map<String, Object> getVCardParams() {
    // empty not null — callers mutate
    if (vCardParams == null) {
      vCardParams = new LinkedHashMap<>();
    }
    return vCardParams;
  }

  // Yasson read-name is the setter; JavaBeans keeps VCardParams for getVCard*
  /**
   * Replaces {@code vCardParams} (RFC 9555 Section 2.15.2). The JSON-B read
   * name is taken from this setter (Eclipse Yasson).
   *
   * @param vCardParams replacement map; {@code null} leaves the field null
   *                    until the next getter allocates an empty map
   */
  @JsonbProperty("vCardParams")
  public void setVCardParams(Map<String, Object> vCardParams) {
    this.vCardParams = vCardParams;
  }

  /**
   * Returns {@code vCardName} (RFC 9555 Section 2.15.3).
   *
   * @return original vCard property name; {@code null} if unset
   */
  @JsonbProperty("vCardName")
  public String getVCardName() {
    return vCardName;
  }

  /**
   * Replaces {@code vCardName} (RFC 9555 Section 2.15.3). The JSON-B read name
   * is taken from this setter (Eclipse Yasson).
   *
   * @param vCardName vCard {@code name} ABNF token; {@code null} clears the
   *                  field
   */
  @JsonbProperty("vCardName")
  public void setVCardName(String vCardName) {
    this.vCardName = vCardName;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Compares {@code @type}, {@code vCardParams}, and
   * {@code vCardName}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when {@code obj} is the same runtime class and those
   *         three fields are equal
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    AbstractJsContactObject other = (AbstractJsContactObject) obj;
    return Objects.equals(type, other.type)
        && Objects.equals(vCardParams, other.vCardParams)
        && Objects.equals(vCardName, other.vCardName);
  }

  /**
   * {@inheritDoc} Hashes {@code @type}, {@code vCardParams}, and
   * {@code vCardName}.
   *
   * @return hash of the three shared fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(type, vCardParams, vCardName);
  }
}
