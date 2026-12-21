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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Relationship of a related Card to this Card (RFC 9553 Section 2.1.8).
 * <p>
 * {@code @type} MUST be {@code "Relation"} if set. Stored as values of
 * {@link Card#getRelatedTo()}, whose keys are the related Card
 * {@code uid}. {@code relation} is {@code String[Boolean]} (optional;
 * default empty object). Keys are relation types; each boolean MUST be
 * {@code true}. An empty set means the relationship is undefined.
 * Enumerated types match the IANA TYPE values of vCard RELATED (RFC 6350
 * Section 6.6.6): {@code acquaintance}, {@code agent}, {@code child},
 * {@code co-resident}, {@code co-worker}, {@code colleague}, {@code contact},
 * {@code crush}, {@code date}, {@code emergency}, {@code friend},
 * {@code kin}, {@code me}, {@code met}, {@code muse}, {@code neighbor},
 * {@code parent}, {@code sibling}, {@code spouse}, {@code sweetheart}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Relation extends AbstractJsContactObject {

  /**
   * Set of relation types (RFC 9553 Section 2.1.8). Optional; default empty.
   * Keys are relation type tokens; each value MUST be {@code true} on the
   * wire.
   */
  private Map<String, Boolean> relation;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Relation"}.
   */
  public Relation() {
    super("Relation");
  }

  /**
   * True when {@code relation} is non-null and non-empty. Does not allocate.
   *
   * @return true when relation types are present
   */
  public boolean hasRelation() {
    return assigned(relation);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the relation-type set (RFC 9553 Section 2.1.8).
   *
   * @return mutable map of type token to {@link Boolean#TRUE}; never null
   */
  public Map<String, Boolean> getRelation() {
    // empty not null — callers mutate
    if (relation == null) {
      relation = new LinkedHashMap<>();
    }
    return relation;
  }

  /**
   * Replaces the relation-type set (RFC 9553 Section 2.1.8).
   *
   * @param relation replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setRelation(Map<String, Boolean> relation) {
    this.relation = relation;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code relation}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and {@code relation} are equal
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    Relation other = (Relation) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(relation, other.relation);
  }

  /**
   * {@inheritDoc} Mixes in {@code relation}.
   *
   * @return hash of superclass plus {@code relation}
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), relation);
  }
}
