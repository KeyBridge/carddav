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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;


/**
 * RFC 9553 Phone.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Phone extends AbstractJsContactObject {

  private String number;
  private Map<String, Boolean> features;
  private Map<String, Boolean> contexts;
  private Integer pref;
  private String label;

  public Phone() {
    super("Phone");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getNumber() {
    return number;
  }

  public void setNumber(String number) {
    this.number = number;
  }
  public Map<String, Boolean> getFeatures() {
    if (features == null) {
      features = new LinkedHashMap<>();
    }
    return features;
  }

  public void setFeatures(Map<String, Boolean> features) {
    this.features = features;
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
  public Integer getPref() {
    return pref;
  }

  public void setPref(Integer pref) {
    this.pref = pref;
  }
  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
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
    Phone other = (Phone) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(number, other.number)
        && Objects.equals(features, other.features)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref)
        && Objects.equals(label, other.label);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), number, features, contexts, pref, label);
  }
}
