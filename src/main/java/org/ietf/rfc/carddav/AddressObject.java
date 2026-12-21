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
 * CardDAV address object resource. {@code href} is the resource id (RFC 6352).
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressObject {

  private String href;
  private String etag;
  private Card card;

  public AddressObject() {
  }

  public AddressObject(String href, Card card) {
    this.href = href;
    this.card = card;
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

  public Card getCard() {
    return card;
  }

  public void setCard(Card card) {
    this.card = card;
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
    AddressObject other = (AddressObject) obj;
    return Objects.equals(href, other.href)
        && Objects.equals(etag, other.etag)
        && Objects.equals(card, other.card);
  }

  @Override
  public int hashCode() {
    return Objects.hash(href, etag, card);
  }
}
