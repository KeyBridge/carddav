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
 * vCard 4 object: a list of properties.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCard {

  private List<VCardProperty> properties = new ArrayList<>();

  public VCard() {
  }

  public void addProperty(VCardProperty property) {
    getProperties().add(property);
  }

  public void addProperty(String name, String value) {
    getProperties().add(new VCardProperty(name, value));
  }

  public List<VCardProperty> properties(String name) {
    List<VCardProperty> found = new ArrayList<>();
    if (properties == null || name == null) {
      return found;
    }
    for (VCardProperty p : properties) {
      if (name.equalsIgnoreCase(p.getName())) {
        found.add(p);
      }
    }
    return found;
  }

  public VCardProperty first(String name) {
    List<VCardProperty> found = properties(name);
    return found.isEmpty() ? null : found.get(0);
  }

  public String firstValue(String name) {
    VCardProperty p = first(name);
    return p == null ? null : p.textValue();
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public List<VCardProperty> getProperties() {
    if (properties == null) {
      properties = new ArrayList<>();
    }
    return properties;
  }

  public void setProperties(List<VCardProperty> properties) {
    this.properties = properties;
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
    VCard other = (VCard) obj;
    return Objects.equals(properties, other.properties);
  }

  @Override
  public int hashCode() {
    return Objects.hash(properties);
  }
}
