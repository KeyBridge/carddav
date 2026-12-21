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
package org.ietf.rfc.carddav;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.ietf.rfc.jscontact.Card;

/**
 * CardDAV address-book collection of {@link AddressObject} resources.
 * <p>
 * Resource identity is {@code href}. Uid uniqueness among Cards is a CRM helper.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressBook {

  private String href;
  private String description;
  private List<AddressObject> addressObjects = new ArrayList<>();

  public AddressBook() {
  }

  public void addAddressObject(AddressObject object) {
    getAddressObjects().add(object);
  }

  public void addAddressObject(String href, Card card) {
    getAddressObjects().add(new AddressObject(href, card));
  }

  /**
   * CRM helper: first object whose Card.uid matches.
   */
  public AddressObject findByUid(String uid) {
    if (uid == null) {
      return null;
    }
    for (AddressObject o : getAddressObjects()) {
      if (o.getCard() != null && uid.equals(o.getCard().getUid())) {
        return o;
      }
    }
    return null;
  }

  public AddressObject findByHref(String href) {
    if (href == null) {
      return null;
    }
    for (AddressObject o : getAddressObjects()) {
      if (href.equals(o.getHref())) {
        return o;
      }
    }
    return null;
  }

  /**
   * CRM helper: uids that appear more than once in this collection.
   */
  public List<String> duplicateUids() {
    Map<String, Integer> counts = new LinkedHashMap<>();
    for (AddressObject o : getAddressObjects()) {
      if (o.getCard() == null || o.getCard().getUid() == null) {
        continue;
      }
      String uid = o.getCard().getUid();
      counts.put(uid, counts.getOrDefault(uid, 0) + 1);
    }
    List<String> dups = new ArrayList<>();
    for (Map.Entry<String, Integer> e : counts.entrySet()) {
      if (e.getValue() > 1) {
        dups.add(e.getKey());
      }
    }
    return dups;
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getHref() {
    return href;
  }

  public void setHref(String href) {
    this.href = href;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public List<AddressObject> getAddressObjects() {
    if (addressObjects == null) {
      addressObjects = new ArrayList<>();
    }
    return addressObjects;
  }

  public void setAddressObjects(List<AddressObject> addressObjects) {
    this.addressObjects = addressObjects;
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
    AddressBook other = (AddressBook) obj;
    return Objects.equals(href, other.href)
        && Objects.equals(description, other.description)
        && Objects.equals(addressObjects, other.addressObjects);
  }

  @Override
  public int hashCode() {
    return Objects.hash(href, description, addressObjects);
  }
}
