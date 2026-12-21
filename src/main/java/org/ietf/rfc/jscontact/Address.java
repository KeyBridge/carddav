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
 * RFC 9553 Address.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Address extends AbstractJsContactObject {

  private List<AddressComponent> components;
  private Boolean isOrdered;
  private String countryCode;
  private String coordinates;
  private String timeZone;
  private Map<String, Boolean> contexts;
  private String full;
  private String defaultSeparator;
  private Integer pref;
  private String phoneticScript;
  private String phoneticSystem;

  public Address() {
    super("Address");
  }


  public void addComponent(AddressComponent component) {
    getComponents().add(component);
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public List<AddressComponent> getComponents() {
    if (components == null) {
      components = new ArrayList<>();
    }
    return components;
  }

  public void setComponents(List<AddressComponent> components) {
    this.components = components;
  }
  public Boolean getIsOrdered() {
    return isOrdered;
  }

  public void setIsOrdered(Boolean isOrdered) {
    this.isOrdered = isOrdered;
  }
  public String getCountryCode() {
    return countryCode;
  }

  public void setCountryCode(String countryCode) {
    this.countryCode = countryCode;
  }
  public String getCoordinates() {
    return coordinates;
  }

  public void setCoordinates(String coordinates) {
    this.coordinates = coordinates;
  }
  public String getTimeZone() {
    return timeZone;
  }

  public void setTimeZone(String timeZone) {
    this.timeZone = timeZone;
  }
  public Map<String, Boolean> getContexts() {
    if (contexts == null) {
      contexts = new LinkedHashMap<>();
    }
    return contexts;
  }

  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  public String getFull() {
    return full;
  }

  public void setFull(String full) {
    this.full = full;
  }
  public String getDefaultSeparator() {
    return defaultSeparator;
  }

  public void setDefaultSeparator(String defaultSeparator) {
    this.defaultSeparator = defaultSeparator;
  }
  public Integer getPref() {
    return pref;
  }

  public void setPref(Integer pref) {
    this.pref = pref;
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
    Address other = (Address) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(components, other.components)
        && Objects.equals(isOrdered, other.isOrdered)
        && Objects.equals(countryCode, other.countryCode)
        && Objects.equals(coordinates, other.coordinates)
        && Objects.equals(timeZone, other.timeZone)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(full, other.full)
        && Objects.equals(defaultSeparator, other.defaultSeparator)
        && Objects.equals(pref, other.pref)
        && Objects.equals(phoneticScript, other.phoneticScript)
        && Objects.equals(phoneticSystem, other.phoneticSystem);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), components, isOrdered, countryCode, coordinates, timeZone, contexts, full, defaultSeparator, pref, phoneticScript, phoneticSystem);
  }
}
