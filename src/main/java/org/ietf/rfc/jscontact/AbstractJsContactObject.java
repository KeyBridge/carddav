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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * RFC 9553 {@code @type} plus RFC 9555 common escape hatches {@code vCardParams}
 * and {@code vCardName}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public abstract class AbstractJsContactObject {

  @JsonbProperty("@type")
  protected String type;

  /**
   * RFC 9555: vCard parameters on the property this object converted from.
   * Values are String or List&lt;String&gt;.
   */
  protected Map<String, Object> vCardParams;

  /**
   * RFC 9555: original vCard property name when several map to one JSContact type.
   */
  protected String vCardName;

  protected AbstractJsContactObject() {
  }

  protected AbstractJsContactObject(String type) {
    this.type = type;
  }

  /**
   * Put a vCard parameter that JSON-B should round-trip as a string or array.
   *
   * @param name  parameter name
   * @param value string or list of strings
   */
  public void putVCardParam(String name, Object value) {
    if (vCardParams == null) {
      vCardParams = new LinkedHashMap<>();
    }
    vCardParams.put(name, value);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  @JsonbProperty("vCardParams")
  public Map<String, Object> getVCardParams() {
    if (vCardParams == null) {
      vCardParams = new LinkedHashMap<>();
    }
    return vCardParams;
  }

  // Yasson read-name is the setter; JavaBeans keeps VCardParams for getVCard*
  @JsonbProperty("vCardParams")
  public void setVCardParams(Map<String, Object> vCardParams) {
    this.vCardParams = vCardParams;
  }

  @JsonbProperty("vCardName")
  public String getVCardName() {
    return vCardName;
  }

  @JsonbProperty("vCardName")
  public void setVCardName(String vCardName) {
    this.vCardName = vCardName;
  }
  //</editor-fold>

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

  @Override
  public int hashCode() {
    return Objects.hash(type, vCardParams, vCardName);
  }
}
