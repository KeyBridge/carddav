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
import org.ietf.rfc.vcard.VCard;

/**
 * CardDAV address-book collection of {@link AddressObject} resources (RFC 6352
 * Section 5.2).
 * <p>
 * Each child's body is a {@link VCard} (RFC 6352 §5.1). JSContact conversion
 * is {@code lib-jscontact} RFC 9555, not this type.
 * <p>
 * Resource identity is {@link AddressObject#getHref()}. vCard UID uniqueness
 * ({@link #findByUid(String)}, {@link #duplicateUids()}) is the RFC 6352 §5.1
 * helper, not the protocol id.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressBook {

  private String href;
  private String description;
  private List<AddressObject> addressObjects = new ArrayList<>();

  /**
   * Default no-arg constructor.
   */
  public AddressBook() {
  }

  /**
   * Append an address object resource.
   *
   * @param object child to add
   */
  public void addAddressObject(AddressObject object) {
    getAddressObjects().add(object);
  }

  /**
   * Append a new {@link AddressObject} with href and vCard body.
   *
   * @param href  CardDAV resource id; may be {@code null}
   * @param vcard vCard body; may be {@code null}
   */
  public void addAddressObject(String href, VCard vcard) {
    getAddressObjects().add(new AddressObject(href, vcard));
  }

  /**
   * First object whose vCard UID equals {@code uid}.
   *
   * @param uid UID to match; {@code null} yields {@code null}
   * @return first match, or {@code null}
   */
  public AddressObject findByUid(String uid) {
    if (uid == null) {
      return null;
    }
    for (AddressObject o : getAddressObjects()) {
      if (o.getVcard() != null && uid.equals(o.getVcard().firstValue("UID"))) {
        return o;
      }
    }
    return null;
  }

  /**
   * First object whose href equals {@code href}.
   *
   * @param href resource id; {@code null} yields {@code null}
   * @return first match, or {@code null}
   */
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
   * vCard UIDs that appear more than once (RFC 6352 §5.1 helper).
   *
   * @return new mutable list; never {@code null}
   */
  public List<String> duplicateUids() {
    Map<String, Integer> counts = new LinkedHashMap<>();
    for (AddressObject o : getAddressObjects()) {
      if (o.getVcard() == null) {
        continue;
      }
      String uid = o.getVcard().firstValue("UID");
      if (uid == null) {
        continue;
      }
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

  /**
   * {@inheritDoc}
   */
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

  /**
   * {@inheritDoc}
   */
  @Override
  public int hashCode() {
    return Objects.hash(href, description, addressObjects);
  }
}
