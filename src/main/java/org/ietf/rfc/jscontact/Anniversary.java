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

import jakarta.json.bind.annotation.JsonbTypeDeserializer;
import java.util.Objects;
import org.ietf.rfc.jscontact.util.AnniversaryDateDeserializer;

/**
 * Memorable date and event for the entity represented by the Card (RFC 9553
 * Section 2.8.1).
 * <p>
 * {@code @type} MUST be {@code "Anniversary"} if set. {@code kind} and
 * {@code date} are mandatory on the wire. {@code date} is
 * {@code PartialDate|Timestamp} with defaultType {@code PartialDate}: omitted
 * {@code @type} on the date object is {@link PartialDate}; a
 * {@link Timestamp} MUST set {@code @type}. Stored on
 * {@link Card#getAnniversaries()} as {@code Id[Anniversary]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Anniversary extends AbstractJsContactObject {

  /**
   * Kind of anniversary (RFC 9553 Section 2.8.1). Mandatory on the wire.
   * Enumerated values: {@code birth}, {@code death}, {@code wedding}.
   */
  private String kind;
  /**
   * Date of the anniversary in the Gregorian calendar (RFC 9553 Section
   * 2.8.1). Mandatory. {@link PartialDate} or {@link Timestamp}; defaultType
   * PartialDate. JSON-B uses {@code AnniversaryDateDeserializer} on this
   * field only.
   */
  @JsonbTypeDeserializer(AnniversaryDateDeserializer.class)
  private AbstractJsContactObject date;
  /**
   * Address associated with this anniversary, e.g. place of birth or death
   * (RFC 9553 Section 2.8.1). Optional.
   */
  private Address place;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Anniversary"}.
   */
  public Anniversary() {
    super("Anniversary");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the anniversary kind (RFC 9553 Section 2.8.1).
   *
   * @return {@code birth}, {@code death}, {@code wedding}, or an extension;
   *         {@code null} if not yet set (invalid on the wire)
   */
  public String getKind() {
    return kind;
  }

  /**
   * Replaces the anniversary kind (RFC 9553 Section 2.8.1).
   *
   * @param kind enumerated kind or extension; {@code null} clears the field
   *             (invalid on the wire)
   */
  public void setKind(String kind) {
    this.kind = kind;
  }
  /**
   * Returns the anniversary date (RFC 9553 Section 2.8.1).
   *
   * @return {@link PartialDate} or {@link Timestamp}; {@code null} if not yet
   *         set (invalid on the wire)
   */
  public AbstractJsContactObject getDate() {
    return date;
  }

  /**
   * Replaces the anniversary date (RFC 9553 Section 2.8.1).
   *
   * @param date {@link PartialDate} or {@link Timestamp}; {@code null} clears
   *             the field (invalid on the wire)
   */
  public void setDate(AbstractJsContactObject date) {
    this.date = date;
  }
  /**
   * Returns the associated place (RFC 9553 Section 2.8.1).
   *
   * @return place address; {@code null} if unset
   */
  public Address getPlace() {
    return place;
  }

  /**
   * Replaces the associated place (RFC 9553 Section 2.8.1).
   *
   * @param place place of birth or death; {@code null} clears the field
   */
  public void setPlace(Address place) {
    this.place = place;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code kind}, {@code date}, and {@code place}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the three anniversary
   *         fields are equal
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    Anniversary other = (Anniversary) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(kind, other.kind)
        && Objects.equals(date, other.date)
        && Objects.equals(place, other.place);
  }

  /**
   * {@inheritDoc} Mixes in {@code kind}, {@code date}, and {@code place}.
   *
   * @return hash of superclass plus the three anniversary fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), kind, date, place);
  }
}
