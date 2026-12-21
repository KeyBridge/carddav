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
 * Personal information of the entity represented by the Card (RFC 9553
 * Section 2.8.4).
 * <p>
 * {@code @type} MUST be {@code "PersonalInfo"} if set. {@code kind} and
 * {@code value} are mandatory on the wire. Enumerated kind values:
 * {@code expertise}, {@code hobby}, {@code interest}. Enumerated
 * {@code level} values: {@code high}, {@code medium}, {@code low}.
 * {@code listAs} is the position among PersonalInfo objects that share the
 * same {@code kind}; when set it MUST be higher than zero. {@code label} is
 * Section 1.5.2. Stored on {@link Card#getPersonalInfo()} as
 * {@code Id[PersonalInfo]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class PersonalInfo extends AbstractJsContactObject {

  /**
   * Kind of personal information (RFC 9553 Section 2.8.4). Mandatory.
   * Enumerated: {@code expertise}, {@code hobby}, {@code interest}.
   */
  private String kind;
  /**
   * The actual information (RFC 9553 Section 2.8.4). Mandatory.
   */
  private String value;
  /**
   * Level of expertise or engagement (RFC 9553 Section 2.8.4). Optional.
   * Enumerated: {@code high}, {@code medium}, {@code low}.
   */
  private String level;
  /**
   * Position among PersonalInfo objects with the same {@code kind} (RFC 9553
   * Section 2.8.4). Optional. UnsignedInt MUST be higher than zero when set.
   */
  private Integer listAs;
  /**
   * Custom label (RFC 9553 Section 1.5.2). Optional.
   */
  private String label;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "PersonalInfo"}.
   */
  public PersonalInfo() {
    super("PersonalInfo");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the kind of personal information (RFC 9553 Section 2.8.4).
   *
   * @return {@code expertise}, {@code hobby}, {@code interest}, or an
   *         extension; {@code null} if not yet set (invalid on the wire)
   */
  public String getKind() {
    return kind;
  }

  /**
   * Replaces the kind (RFC 9553 Section 2.8.4).
   *
   * @param kind enumerated kind or extension; {@code null} clears the field
   *             (invalid on the wire)
   */
  public void setKind(String kind) {
    this.kind = kind;
  }
  /**
   * Returns the information value (RFC 9553 Section 2.8.4).
   *
   * @return free-text value; {@code null} if not yet set (invalid on the wire)
   */
  public String getValue() {
    return value;
  }

  /**
   * Replaces the information value (RFC 9553 Section 2.8.4).
   *
   * @param value free-text value; {@code null} clears the field (invalid on
   *              the wire)
   */
  public void setValue(String value) {
    this.value = value;
  }
  /**
   * Returns the engagement level (RFC 9553 Section 2.8.4).
   *
   * @return {@code high}, {@code medium}, {@code low}, or an extension;
   *         {@code null} if unset
   */
  public String getLevel() {
    return level;
  }

  /**
   * Replaces the engagement level (RFC 9553 Section 2.8.4).
   *
   * @param level enumerated level or extension; {@code null} clears the field
   */
  public void setLevel(String level) {
    this.level = level;
  }
  /**
   * Returns the list position among same-kind entries (RFC 9553 Section
   * 2.8.4).
   *
   * @return UnsignedInt greater than zero; {@code null} if unset
   */
  public Integer getListAs() {
    return listAs;
  }

  /**
   * Replaces the list position (RFC 9553 Section 2.8.4).
   *
   * @param listAs UnsignedInt greater than zero; {@code null} clears the field
   */
  public void setListAs(Integer listAs) {
    this.listAs = listAs;
  }
  /**
   * Returns the custom label (RFC 9553 Section 1.5.2).
   *
   * @return display label; {@code null} if unset
   */
  public String getLabel() {
    return label;
  }

  /**
   * Replaces the custom label (RFC 9553 Section 1.5.2).
   *
   * @param label display label; {@code null} clears the field
   */
  public void setLabel(String label) {
    this.label = label;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code kind}, {@code value}, {@code level},
   * {@code listAs}, and {@code label}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the five PersonalInfo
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
    PersonalInfo other = (PersonalInfo) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(kind, other.kind)
        && Objects.equals(value, other.value)
        && Objects.equals(level, other.level)
        && Objects.equals(listAs, other.listAs)
        && Objects.equals(label, other.label);
  }

  /**
   * {@inheritDoc} Mixes in the five PersonalInfo fields.
   *
   * @return hash of superclass plus the five PersonalInfo fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), kind, value, level, listAs, label);
  }
}
