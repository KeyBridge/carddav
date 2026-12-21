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

import java.util.Objects;

/**
 * One component of an {@link Address} (RFC 9553 Section 2.5.1.2).
 * <p>
 * {@code @type} MUST be {@code "AddressComponent"} if set. {@code value} and
 * {@code kind} are mandatory on the wire. Enumerated kind values:
 * <ul>
 *   <li>{@code room} — room, suite number, or identifier</li>
 *   <li>{@code apartment} — apartment, unit, or box number</li>
 *   <li>{@code floor} — floor or level</li>
 *   <li>{@code building} — building, tower, or condominium</li>
 *   <li>{@code number} — street number; not restricted to numeric values</li>
 *   <li>{@code name} — street name</li>
 *   <li>{@code block} — block name or number</li>
 *   <li>{@code subdistrict} — subdistrict, ward, or other subunit</li>
 *   <li>{@code district} — district name</li>
 *   <li>{@code locality} — municipality, city, town, village, or post town</li>
 *   <li>{@code region} — province, state, prefecture, county, or canton</li>
 *   <li>{@code postcode} — postal / ZIP code</li>
 *   <li>{@code country} — country name</li>
 *   <li>{@code direction} — cardinal direction or quadrant</li>
 *   <li>{@code landmark} — prominent feature that can substitute street
 *       name and number</li>
 *   <li>{@code postOfficeBox} — post office box number or identifier</li>
 *   <li>{@code separator} — formatting separator between two ordered
 *       non-separator components; MUST NOT be used when Address
 *       {@code isOrdered} is {@code false}</li>
 * </ul>
 * If {@code phonetic} is set, at least one of the parent Address
 * {@code phoneticSystem} or {@code phoneticScript} MUST be set (RFC 9553
 * Section 1.5.4).
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressComponent extends AbstractJsContactObject {

  /**
   * Value of the address component (RFC 9553 Section 2.5.1.2). Mandatory.
   */
  private String value;
  /**
   * Kind of the address component (RFC 9553 Section 2.5.1.2). Mandatory.
   */
  private String kind;
  /**
   * Pronunciation of this component (RFC 9553 Section 2.5.1.2 and Section
   * 1.5.4). Optional. If set, parent Address {@code phoneticSystem} or
   * {@code phoneticScript} MUST be set.
   */
  private String phonetic;

  /**
   * Default no-arg constructor. Sets {@code @type} to
   * {@code "AddressComponent"}.
   */
  public AddressComponent() {
    super("AddressComponent");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the component value (RFC 9553 Section 2.5.1.2).
   *
   * @return component text; {@code null} if not yet set (invalid on the wire)
   */
  public String getValue() {
    return value;
  }

  /**
   * Replaces the component value (RFC 9553 Section 2.5.1.2).
   *
   * @param value component text; {@code null} clears the field (invalid on the
   *              wire)
   */
  public void setValue(String value) {
    this.value = value;
  }
  /**
   * Returns the component kind (RFC 9553 Section 2.5.1.2).
   *
   * @return kind token; {@code null} if not yet set (invalid on the wire)
   */
  public String getKind() {
    return kind;
  }

  /**
   * Replaces the component kind (RFC 9553 Section 2.5.1.2).
   *
   * @param kind enumerated kind or extension; {@code null} clears the field
   *             (invalid on the wire)
   */
  public void setKind(String kind) {
    this.kind = kind;
  }
  /**
   * Returns the phonetic representation (RFC 9553 Section 1.5.4).
   *
   * @return pronunciation; {@code null} if unset
   */
  public String getPhonetic() {
    return phonetic;
  }

  /**
   * Replaces the phonetic representation (RFC 9553 Section 1.5.4).
   *
   * @param phonetic pronunciation; {@code null} clears the field
   */
  public void setPhonetic(String phonetic) {
    this.phonetic = phonetic;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code value}, {@code kind}, and
   * {@code phonetic}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the three component fields
   *         are equal
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    AddressComponent other = (AddressComponent) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(value, other.value)
        && Objects.equals(kind, other.kind)
        && Objects.equals(phonetic, other.phonetic);
  }

  /**
   * {@inheritDoc} Mixes in {@code value}, {@code kind}, and {@code phonetic}.
   *
   * @return hash of superclass plus the three component fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), value, kind, phonetic);
  }
}
