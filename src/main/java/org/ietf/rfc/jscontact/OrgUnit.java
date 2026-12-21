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
 * Organizational unit of an {@link Organization} (RFC 9553 Section 2.2.3).
 * <p>
 * {@code @type} MUST be {@code "OrgUnit"} if set. {@code name} is mandatory
 * on the wire. Units on {@link Organization#getUnits()} are ordered descending
 * by hierarchy. {@code sortAs} compares this unit with other units at the same
 * array index (same hierarchy level); if unset, {@code name} MAY be used.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class OrgUnit extends AbstractJsContactObject {

  /**
   * Name of the organizational unit (RFC 9553 Section 2.2.3). Mandatory on
   * the wire.
   */
  private String name;
  /**
   * Verbatim string to compare when sorting this unit against others at the
   * same hierarchy level (RFC 9553 Section 2.2.3). Optional.
   */
  private String sortAs;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "OrgUnit"}.
   */
  public OrgUnit() {
    super("OrgUnit");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the unit name (RFC 9553 Section 2.2.3).
   *
   * @return unit name; {@code null} if not yet set (invalid on the wire)
   */
  public String getName() {
    return name;
  }

  /**
   * Replaces the unit name (RFC 9553 Section 2.2.3).
   *
   * @param name unit name; {@code null} clears the field (invalid on the wire)
   */
  public void setName(String name) {
    this.name = name;
  }
  /**
   * Returns the sort key for this hierarchy level (RFC 9553 Section 2.2.3).
   *
   * @return sort string; {@code null} means compare by {@link #getName()}
   */
  public String getSortAs() {
    return sortAs;
  }

  /**
   * Replaces the sort key (RFC 9553 Section 2.2.3).
   *
   * @param sortAs verbatim sort string; {@code null} clears the field
   */
  public void setSortAs(String sortAs) {
    this.sortAs = sortAs;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code name} and {@code sortAs}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields, {@code name}, and
   *         {@code sortAs} are equal
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    OrgUnit other = (OrgUnit) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(name, other.name)
        && Objects.equals(sortAs, other.sortAs);
  }

  /**
   * {@inheritDoc} Mixes in {@code name} and {@code sortAs}.
   *
   * @return hash of superclass plus {@code name} and {@code sortAs}
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), name, sortAs);
  }
}
