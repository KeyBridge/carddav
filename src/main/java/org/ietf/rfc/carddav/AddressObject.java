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
import org.ietf.rfc.vcard.VCard;

/**
 * CardDAV address object resource (RFC 6352 Section 5.1).
 * <p>
 * An address object resource is a child of an address-book collection and
 * holds a single contact. RFC 6352 uses vCard as the default body and
 * requires that vCard UID be unique in the collection (RFC 6352 §5.1). The
 * body is a {@link VCard}. JSContact lives in {@code lib-jscontact}.
 * <p>
 * {@link #href} is the CardDAV resource identifier: the URL of this child in
 * the collection (RFC 6352 §5.2, §6.3.2). {@link VCard} UID is the vCard
 * identity (RFC 6350 UID). They are not interchangeable.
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
   */
  private String href;

  /**
   * Strong entity tag of this address object resource (RFC 6352 §6.3.2.3).
   */
  private String etag;

  /**
   * vCard body of this address object (RFC 6352 §5.1).
   */
  private VCard vcard;

  /**
   * Default no-arg constructor.
   */
  public AddressObject() {
  }

  /**
   * Construct an address object with resource id and vCard body.
   *
   * @param href  CardDAV resource id; may be {@code null}
   * @param vcard vCard body; may be {@code null}
   */
  public AddressObject(String href, VCard vcard) {
    this.href = href;
    this.vcard = vcard;
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getHref() {
    return href;
  }

  public void setHref(String href) {
    this.href = href;
  }

  public String getEtag() {
    return etag;
  }

  public void setEtag(String etag) {
    this.etag = etag;
  }

  public VCard getVcard() {
    return vcard;
  }

  public void setVcard(VCard vcard) {
    this.vcard = vcard;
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
    AddressObject other = (AddressObject) obj;
    return Objects.equals(href, other.href)
        && Objects.equals(etag, other.etag)
        && Objects.equals(vcard, other.vcard);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public int hashCode() {
    return Objects.hash(href, etag, vcard);
  }
}
