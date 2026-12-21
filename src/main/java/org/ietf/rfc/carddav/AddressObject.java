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

import java.util.Objects;
import org.ietf.rfc.jscontact.Card;

/**
 * CardDAV address object resource (RFC 6352 Section 5.1).
 * <p>
 * An address object resource is a child of an address-book collection and
 * holds a single contact. RFC 6352 uses vCard as the default body and
 * requires that vCard UID be unique in the collection (RFC 6352 §5.1). In
 * this library the body is a JSContact {@link Card} (RFC 9553), not vCard
 * text: JSContact is the canonical contact. vCard/jCard remain conversion and
 * codec surfaces.
 * <p>
 * {@link #href} is the CardDAV resource identifier: the URL of this child in
 * the collection (RFC 6352 §5.2, §6.3.2). That URL is arbitrary and need not
 * relate to any Card property. {@link Card#getUid()} is the JSContact
 * identity (RFC 9553 §2.1.9). They are not interchangeable. UID uniqueness
 * inside a collection is a CRM helper on {@link AddressBook}, not this
 * resource id.
 * <p>
 * {@link #etag} is the strong entity tag of the resource (RFC 6352
 * §6.3.2.3 DAV:getetag / ETag). This type stores the value; it does not
 * compute or validate HTTP ETags.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressObject {

  /**
   * CardDAV resource id: the collection-child URL (RFC 6352 §5.2, §6.3.2).
   * <p>
   * Not {@link Card#getUid()}. May be {@code null} when the object is not yet
   * named in a collection.
   */
  private String href;

  /**
   * Strong entity tag of this address object resource (RFC 6352 §6.3.2.3).
   * <p>
   * Optional. Stored as received; this type does not quote or generate ETags.
   */
  private String etag;

  /**
   * JSContact body of this address object (library choice versus RFC 6352
   * §5.1 default vCard).
   * <p>
   * One Card per resource. May be {@code null} when the body is not loaded.
   */
  private Card card;

  /**
   * Default no-arg constructor.
   */
  public AddressObject() {
  }

  /**
   * Construct an address object with resource id and JSContact body.
   * <p>
   * ETag is left unset.
   *
   * @param href CardDAV resource id (RFC 6352 §6.3.2); may be {@code null}
   * @param card JSContact body; may be {@code null}
   */
  public AddressObject(String href, Card card) {
    this.href = href;
    this.card = card;
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * CardDAV resource id (RFC 6352 §5.2 / §6.3.2).
   *
   * @return the href, or {@code null} when unset
   */
  public String getHref() {
    return href;
  }

  /**
   * Set the CardDAV resource id (RFC 6352 §5.2 / §6.3.2).
   *
   * @param href collection-child URL; {@code null} clears it
   */
  public void setHref(String href) {
    this.href = href;
  }

  /**
   * Strong entity tag (RFC 6352 §6.3.2.3).
   *
   * @return the etag, or {@code null} when unset
   */
  public String getEtag() {
    return etag;
  }

  /**
   * Set the strong entity tag (RFC 6352 §6.3.2.3).
   *
   * @param etag ETag value as stored; {@code null} clears it
   */
  public void setEtag(String etag) {
    this.etag = etag;
  }

  /**
   * JSContact body of this resource.
   *
   * @return the Card, or {@code null} when unset
   */
  public Card getCard() {
    return card;
  }

  /**
   * Set the JSContact body of this resource.
   *
   * @param card contact body; {@code null} clears it
   */
  public void setCard(Card card) {
    this.card = card;
  }
  //</editor-fold>

  /**
   * {@inheritDoc}
   * <p>
   * Equality is href, etag, and card. Resource id participates; Card uid
   * participates only as part of Card equality, not as a substitute for href.
   *
   * @param obj other object; {@code null} yields {@code false}
   * @return {@code true} when {@code obj} is an AddressObject with equal fields
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    AddressObject other = (AddressObject) obj;
    return Objects.equals(href, other.href)
        && Objects.equals(etag, other.etag)
        && Objects.equals(card, other.card);
  }

  /**
   * {@inheritDoc}
   * <p>
   * Hash of href, etag, and card.
   *
   * @return hash of href, etag, and card
   */
  @Override
  public int hashCode() {
    return Objects.hash(href, etag, card);
  }
}
