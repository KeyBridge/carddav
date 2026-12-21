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
package org.ietf.rfc.vcard;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * One vCard property parameter (possibly multi-valued).
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardParameter {

  private String name;
  private List<String> values = new ArrayList<>();

  public VCardParameter() {
  }

  public VCardParameter(String name, String value) {
    this.name = name;
    this.values.add(value);
  }

  public void addValue(String value) {
    getValues().add(value);
  }

  public String firstValue() {
    return values == null || values.isEmpty() ? null : values.get(0);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<String> getValues() {
    if (values == null) {
      values = new ArrayList<>();
    }
    return values;
  }

  public void setValues(List<String> values) {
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
    VCardParameter other = (VCardParameter) obj;
    return Objects.equals(name, other.name) && Objects.equals(values, other.values);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, values);
  }
}
