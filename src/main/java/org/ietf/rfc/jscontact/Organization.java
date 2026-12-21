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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Company or organization name and units associated with the Card (RFC 9553
 * Section 2.2.3).
 * <p>
 * {@code @type} MUST be {@code "Organization"} if set. At least one of
 * {@code name} and {@code units} MUST be set. {@code units} is ordered
 * descending by hierarchy and MUST contain at least one entry when set.
 * {@code sortAs} compares this organization by name; if unset, {@code name}
 * MAY be used. {@code contexts} is RFC 9553 Section 1.5.1. Stored on
 * {@link Card#getOrganizations()} as {@code Id[Organization]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Organization extends AbstractJsContactObject {

  /**
   * Name of the organization (RFC 9553 Section 2.2.3). Optional, but at least
   * one of {@code name} and {@link #units} MUST be set.
   */
  private String name;
  /**
   * Organizational units, descending by hierarchy (RFC 9553 Section 2.2.3).
   * Optional. If set, MUST contain at least one {@link OrgUnit}.
   */
  private List<OrgUnit> units;
  /**
   * Verbatim string to compare when sorting by name (RFC 9553 Section 2.2.3).
   * Optional.
   */
  private String sortAs;
  /**
   * Contexts in which association with the organization applies (RFC 9553
   * Section 1.5.1). Optional.
   */
  private Map<String, Boolean> contexts;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Organization"}.
   */
  public Organization() {
    super("Organization");
  }


  /**
   * Appends a unit to {@link #getUnits()}. Java helper, not a wire field.
   *
   * @param unit unit to add; {@code null} is stored as a null list element
   */
  public void addUnit(OrgUnit unit) {
    getUnits().add(unit);
  }

  /**
   * True when {@code units} is non-null and non-empty. Does not allocate.
   *
   * @return true when units are present
   */
  public boolean hasUnits() {
    return assigned(units);
  }

  /**
   * True when {@code contexts} is non-null and non-empty. Does not allocate.
   *
   * @return true when contexts are present
   */
  public boolean hasContexts() {
    return assigned(contexts);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the organization name (RFC 9553 Section 2.2.3).
   *
   * @return organization name; {@code null} if unset
   */
  public String getName() {
    return name;
  }

  /**
   * Replaces the organization name (RFC 9553 Section 2.2.3).
   *
   * @param name organization name; {@code null} clears the field
   */
  public void setName(String name) {
    this.name = name;
  }
  /**
   * Returns organizational units (RFC 9553 Section 2.2.3).
   *
   * @return mutable list ordered descending by hierarchy; never null
   */
  public List<OrgUnit> getUnits() {
    // empty not null — callers mutate
    if (units == null) {
      units = new ArrayList<>();
    }
    return units;
  }

  /**
   * Replaces organizational units (RFC 9553 Section 2.2.3).
   *
   * @param units replacement list; {@code null} leaves the field null until
   *              the next getter allocates an empty list
   */
  public void setUnits(List<OrgUnit> units) {
    this.units = units;
  }
  /**
   * Returns the sort key for the organization name (RFC 9553 Section 2.2.3).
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
  /**
   * Returns association contexts (RFC 9553 Section 1.5.1).
   *
   * @return mutable map of context token to {@link Boolean#TRUE}; never null
   */
  public Map<String, Boolean> getContexts() {
    // empty not null — callers mutate
    if (contexts == null) {
      contexts = new LinkedHashMap<>();
    }
    return contexts;
  }

  /**
   * Replaces association contexts (RFC 9553 Section 1.5.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code name}, {@code units}, {@code sortAs},
   * and {@code contexts}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the four organization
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
    Organization other = (Organization) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(name, other.name)
        && Objects.equals(units, other.units)
        && Objects.equals(sortAs, other.sortAs)
        && Objects.equals(contexts, other.contexts);
  }

  /**
   * {@inheritDoc} Mixes in {@code name}, {@code units}, {@code sortAs}, and
   * {@code contexts}.
   *
   * @return hash of superclass plus the four organization fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), name, units, sortAs, contexts);
  }
}
