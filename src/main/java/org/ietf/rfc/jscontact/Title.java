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
 * Job title or functional position of the entity represented by the Card
 * (RFC 9553 Section 2.2.5).
 * <p>
 * {@code @type} MUST be {@code "Title"} if set. {@code name} is mandatory on
 * the wire. {@code kind} is optional; default {@code title}. Enumerated kind
 * values: {@code title} (organizational position), {@code role} (more
 * temporary assignment). {@code organizationId} is an RFC 9553 Section 1.4.1
 * {@code Id} into {@link Card#getOrganizations()}. Stored on
 * {@link Card#getTitles()} as {@code Id[Title]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Title extends AbstractJsContactObject {

  /**
   * Title or role name (RFC 9553 Section 2.2.5). Mandatory on the wire.
   */
  private String name;
  /**
   * Organizational or situational kind (RFC 9553 Section 2.2.5). Optional;
   * default {@code title}. Enumerated: {@code title}, {@code role}.
   */
  private String kind;
  /**
   * Id of the organization in which this title is held (RFC 9553 Section
   * 2.2.5). Optional. Key into Card {@code organizations}.
   */
  private String organizationId;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Title"}.
   */
  public Title() {
    super("Title");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the title or role name (RFC 9553 Section 2.2.5).
   *
   * @return name; {@code null} if not yet set (invalid on the wire)
   */
  public String getName() {
    return name;
  }

  /**
   * Replaces the title or role name (RFC 9553 Section 2.2.5).
   *
   * @param name title text; {@code null} clears the field (invalid on the
   *             wire)
   */
  public void setName(String name) {
    this.name = name;
  }
  /**
   * Returns the title kind (RFC 9553 Section 2.2.5).
   *
   * @return {@code title}, {@code role}, or an extension; {@code null} means
   *         default {@code title}
   */
  public String getKind() {
    return kind;
  }

  /**
   * Replaces the title kind (RFC 9553 Section 2.2.5).
   *
   * @param kind enumerated kind or extension; {@code null} means default
   *             {@code title}
   */
  public void setKind(String kind) {
    this.kind = kind;
  }
  /**
   * Returns the organization Id (RFC 9553 Section 2.2.5).
   *
   * @return Id into Card {@code organizations}; {@code null} if unset
   */
  public String getOrganizationId() {
    return organizationId;
  }

  /**
   * Replaces the organization Id (RFC 9553 Section 2.2.5).
   *
   * @param organizationId RFC 9553 Section 1.4.1 Id; {@code null} clears the
   *                       field
   */
  public void setOrganizationId(String organizationId) {
    this.organizationId = organizationId;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code name}, {@code kind}, and
   * {@code organizationId}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the three Title fields are
   *         equal
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    Title other = (Title) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(name, other.name)
        && Objects.equals(kind, other.kind)
        && Objects.equals(organizationId, other.organizationId);
  }

  /**
   * {@inheritDoc} Mixes in {@code name}, {@code kind}, and
   * {@code organizationId}.
   *
   * @return hash of superclass plus the three Title fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), name, kind, organizationId);
  }
}
