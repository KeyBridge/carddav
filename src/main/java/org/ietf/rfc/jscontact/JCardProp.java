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
 * RFC 7095 jCard property array used by RFC 9555 {@code vCardProps}:
 * {@code [name, params, type, ...values]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class JCardProp {

  private String name;
  private Map<String, Object> parameters = new LinkedHashMap<>();
  private String valueType;
  private List<Object> values = new ArrayList<>();

  public JCardProp() {
  }

  public JCardProp(String name, Map<String, Object> parameters, String valueType, Object value) {
    this.name = name;
    this.parameters = parameters != null ? parameters : new LinkedHashMap<>();
    this.valueType = valueType;
    this.values = new ArrayList<>();
    if (value != null) {
      this.values.add(value);
    }
  }

  public void addValue(Object value) {
    getValues().add(value);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Map<String, Object> getParameters() {
    if (parameters == null) {
      parameters = new LinkedHashMap<>();
    }
    return parameters;
  }

  public void setParameters(Map<String, Object> parameters) {
    this.parameters = parameters;
  }

  public String getValueType() {
    return valueType;
  }

  public void setValueType(String valueType) {
    this.valueType = valueType;
  }

  public List<Object> getValues() {
    if (values == null) {
      values = new ArrayList<>();
    }
    return values;
  }

  public void setValues(List<Object> values) {
    this.values = values;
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
    JCardProp other = (JCardProp) obj;
    return Objects.equals(name, other.name)
        && Objects.equals(parameters, other.parameters)
        && Objects.equals(valueType, other.valueType)
        && Objects.equals(values, other.values);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, parameters, valueType, values);
  }
}
