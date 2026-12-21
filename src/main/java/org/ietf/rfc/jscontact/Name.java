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
 * RFC 9553 Name.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Name extends AbstractJsContactObject {

  private List<NameComponent> components;
  private Boolean isOrdered;
  private String defaultSeparator;
  private String full;
  private Map<String, String> sortAs;
  private String phoneticScript;
  private String phoneticSystem;

  public Name() {
    super("Name");
  }


  public void addComponent(NameComponent component) {
    getComponents().add(component);
  }

  /**
   * Join ordered components for display.
   */
  public String displayName() {
    if (full != null && !full.isEmpty()) {
      return full;
    }
    if (components == null || components.isEmpty()) {
      return null;
    }
    String sep = defaultSeparator != null ? defaultSeparator : " ";
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < components.size(); i++) {
      NameComponent c = components.get(i);
      if (c == null || c.getValue() == null) {
        continue;
      }
      if ("separator".equals(c.getKind())) {
        sb.append(c.getValue());
      } else {
        if (sb.length() > 0 && (i == 0 || components.get(i - 1) == null
            || !"separator".equals(components.get(i - 1).getKind()))) {
          sb.append(sep);
        }
        sb.append(c.getValue());
      }
    }
    return sb.toString();
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public List<NameComponent> getComponents() {
    if (components == null) {
      components = new ArrayList<>();
    }
    return components;
  }

  public void setComponents(List<NameComponent> components) {
    this.components = components;
  }
  public Boolean getIsOrdered() {
    return isOrdered;
  }

  public void setIsOrdered(Boolean isOrdered) {
    this.isOrdered = isOrdered;
  }
  public String getDefaultSeparator() {
    return defaultSeparator;
  }

  public void setDefaultSeparator(String defaultSeparator) {
    this.defaultSeparator = defaultSeparator;
  }
  public String getFull() {
    return full;
  }

  public void setFull(String full) {
    this.full = full;
  }
  public Map<String, String> getSortAs() {
    if (sortAs == null) {
      sortAs = new LinkedHashMap<>();
    }
    return sortAs;
  }

  public void setSortAs(Map<String, String> sortAs) {
    this.sortAs = sortAs;
  }
  public String getPhoneticScript() {
    return phoneticScript;
  }

  public void setPhoneticScript(String phoneticScript) {
    this.phoneticScript = phoneticScript;
  }
  public String getPhoneticSystem() {
    return phoneticSystem;
  }

  public void setPhoneticSystem(String phoneticSystem) {
    this.phoneticSystem = phoneticSystem;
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
    Name other = (Name) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(components, other.components)
        && Objects.equals(isOrdered, other.isOrdered)
        && Objects.equals(defaultSeparator, other.defaultSeparator)
        && Objects.equals(full, other.full)
        && Objects.equals(sortAs, other.sortAs)
        && Objects.equals(phoneticScript, other.phoneticScript)
        && Objects.equals(phoneticSystem, other.phoneticSystem);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), components, isOrdered, defaultSeparator, full, sortAs, phoneticScript, phoneticSystem);
  }
}
