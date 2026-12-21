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
 * RFC 9553 EmailAddress.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class EmailAddress extends AbstractJsContactObject {

  private String address;
  private Map<String, Boolean> contexts;
  private Integer pref;
  private String label;

  public EmailAddress() {
    super("EmailAddress");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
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
    EmailAddress other = (EmailAddress) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(address, other.address)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref)
        && Objects.equals(label, other.label);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), address, contexts, pref, label);
  }
}
