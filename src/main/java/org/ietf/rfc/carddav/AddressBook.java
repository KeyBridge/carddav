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
 * CardDAV address-book collection of {@link AddressObject} resources (RFC 6352
 * Section 5.2).
 * <p>
 * An address book collection is identified by a URL and contains address
 * object resources as its top-level non-collection children (RFC 6352 §4,
 * §5.2). This type is that logical collection: a local {@code href} for the
 * collection URL, an optional human-readable {@code description} (the
 * CARDDAV:addressbook-description property, RFC 6352 §6.2.1), and a list of
 * {@link AddressObject} children. It is not a WebDAV collection, does not
 * implement MKCOL, and does not nest address-book collections (RFC 6352
 * §5.2 restriction b).
 * <p>
 * RFC 6352 stores vCard components in those children. In this library each
 * child's body is a JSContact {@link Card} (RFC 9553), not vCard text. That
 * is a library choice: JSContact is the canonical contact; vCard and jCard
 * remain conversion and codec surfaces.
 * <p>
 * Resource identity in the protocol is {@link AddressObject#getHref()} (RFC
 * 6352 §6.3.2: the URL is arbitrary and need not relate to vCard
 * properties). {@link Card#getUid()} is JSContact identity. RFC 6352 §5.1
 * requires the vCard UID unique in the collection; {@link #findByUid(String)}
 * and {@link #duplicateUids()} are CRM helpers for that rule, not the
 * protocol id.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressBook {

  /**
   * Collection URL identifying this address book (RFC 6352 §5.2).
   * <p>
   * Local field only; this type does not bind it to a WebDAV resource. May be
   * {@code null} when the collection is not yet named.
   */
  private String href;

  /**
   * Human-readable description of the collection (RFC 6352 §6.2.1
   * CARDDAV:addressbook-description).
   * <p>
   * Optional. Presentation cue for users (“soccer team members”); not a
   * protocol resource id.
   */
  private String description;

  /**
   * Address object resources contained in this collection (RFC 6352 §5.1,
   * §5.2).
   * <p>
   * Never exposed as {@code null} by {@link #getAddressObjects()}; an unset
   * list is allocated empty and mutable. Order is insertion order.
   */
  private List<AddressObject> addressObjects = new ArrayList<>();

  /**
   * Default no-arg constructor.
   */
  public AddressBook() {
  }

  /**
   * Append an address object resource to this collection (RFC 6352 §5.2).
   * <p>
   * Does not enforce href uniqueness or Card uid uniqueness. Callers that
   * need the RFC 6352 §5.1 UID rule can check {@link #duplicateUids()} or
   * {@link #findByUid(String)}.
   *
   * @param object child to add; {@code null} is stored as a list element
   */
  public void addAddressObject(AddressObject object) {
    getAddressObjects().add(object);
  }

  /**
   * Append a new {@link AddressObject} with the given href and Card body.
   * <p>
   * Convenience for {@link #addAddressObject(AddressObject)}. ETag is left
   * unset.
   *
   * @param href CardDAV resource id of the child (RFC 6352 §6.3.2); may be
   *             {@code null}
   * @param card JSContact body; may be {@code null}
   */
  public void addAddressObject(String href, Card card) {
    getAddressObjects().add(new AddressObject(href, card));
  }

  /**
   * CRM helper: first object whose {@link Card#getUid()} equals {@code uid}.
   * <p>
   * This is not the CardDAV resource id. Protocol identity is
   * {@link AddressObject#getHref()}. RFC 6352 §5.1 says vCard UID MUST be
   * unique in a collection; this lookup assumes that helper rule. Matching is
   * exact string equality. Objects with a {@code null} Card are skipped.
   *
   * @param uid JSContact uid to match; {@code null} yields {@code null}
   * @return the first matching object, or {@code null} when none match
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

  /**
   * First object whose {@link AddressObject#getHref()} equals {@code href}.
   * <p>
   * Href is the CardDAV resource id (RFC 6352 §5.2 / §6.3.2), not
   * {@link Card#getUid()}. Matching is exact string equality.
   *
   * @param href collection-child URL to match; {@code null} yields {@code null}
   * @return the first matching object, or {@code null} when none match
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
   * CRM helper: Card uids that appear more than once in this collection.
   * <p>
   * RFC 6352 §5.1 requires vCard UID unique in a collection. This method
   * reports JSContact {@link Card#getUid()} values that violate that helper
   * rule. Objects with a {@code null} Card or {@code null} uid are ignored.
   * Order follows first occurrence.
   *
   * @return a new mutable list of duplicate uids; never {@code null}, empty
   *         when all present uids are unique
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
  /**
   * Collection URL (RFC 6352 §5.2).
   *
   * @return the href, or {@code null} when unset
   */
  public String getHref() {
    return href;
  }

  /**
   * Set the collection URL (RFC 6352 §5.2).
   *
   * @param href collection identifier; {@code null} clears it
   */
  public void setHref(String href) {
    this.href = href;
  }

  /**
   * Human-readable collection description (RFC 6352 §6.2.1).
   *
   * @return the description, or {@code null} when unset
   */
  public String getDescription() {
    return description;
  }

  /**
   * Set the human-readable collection description (RFC 6352 §6.2.1).
   *
   * @param description presentation text; {@code null} clears it
   */
  public void setDescription(String description) {
    this.description = description;
  }

  /**
   * Address object children of this collection (RFC 6352 §5.1, §5.2).
   * <p>
   * Never returns {@code null}. An unset field is replaced with an empty
   * mutable list that callers may add to.
   *
   * @return the live list of children; never {@code null}
   */
  public List<AddressObject> getAddressObjects() {
    if (addressObjects == null) {
      addressObjects = new ArrayList<>();
    }
    return addressObjects;
  }

  /**
   * Replace the address object list.
   * <p>
   * {@code null} is stored as-is; the next {@link #getAddressObjects()}
   * allocates an empty list.
   *
   * @param addressObjects new child list; {@code null} allowed
   */
  public void setAddressObjects(List<AddressObject> addressObjects) {
    this.addressObjects = addressObjects;
  }
  //</editor-fold>

  /**
   * {@inheritDoc}
   * <p>
   * Equality is href, description, and the address-object list, in that
   * order. Two collections with the same Cards under different hrefs are not
   * equal.
   *
   * @param obj other object; {@code null} yields {@code false}
   * @return {@code true} when {@code obj} is an AddressBook with equal fields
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
   * <p>
   * Hash of href, description, and the address-object list.
   *
   * @return hash of the three equality fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(href, description, addressObjects);
  }
}
