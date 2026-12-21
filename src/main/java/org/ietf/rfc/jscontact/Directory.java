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
 * Directory containing information about the entity represented by the Card
 * (RFC 9553 Section 2.6.2).
 * <p>
 * Has all properties of {@link AbstractResource} (RFC 9553 Section 1.4.4),
 * plus {@link #listAs}. {@code @type} MUST be {@code "Directory"} if set,
 * never {@code "Resource"}. {@code kind} is mandatory on the wire.
 * Enumerated kind values:
 * <ul>
 *   <li>{@code directory} — a directory service the entity is part of (e.g.
 *       a company directory)</li>
 *   <li>{@code entry} — the specific URI of the entity <em>within</em> a
 *       directory</li>
 * </ul>
 * {@code uri} is mandatory on the wire. Stored on
 * {@link Card#getDirectories()} as {@code Id[Directory]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Directory extends AbstractResource {

  /**
   * Position of this directory among Directory objects that share the same
   * {@code kind} on the Card (RFC 9553 Section 2.6.2). Optional. UnsignedInt
   * MUST be higher than zero when set. Duplicate or missing {@code listAs}
   * values sort in an implementation-specific order.
   */
  private Integer listAs;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Directory"}.
   */
  public Directory() {
    super("Directory");
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the list position among same-kind directories (RFC 9553 Section
   * 2.6.2).
   *
   * @return UnsignedInt greater than zero; {@code null} if unset
   */
  public Integer getListAs() {
    return listAs;
  }

  /**
   * Replaces the list position among same-kind directories (RFC 9553 Section
   * 2.6.2).
   *
   * @param listAs UnsignedInt greater than zero; {@code null} clears the field
   */
  public void setListAs(Integer listAs) {
    this.listAs = listAs;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code listAs} after the Resource fields.
   *
   * @param obj other instance; {@code null} yields {@code false} via
   *            {@code super.equals}
   * @return {@code true} when Resource equality holds and {@code listAs} is
   *         equal
   */
  @Override
  public boolean equals(Object obj) {
    if (!super.equals(obj)) {
      return false;
    }
    Directory other = (Directory) obj;
    return Objects.equals(listAs, other.listAs);
  }

  /**
   * {@inheritDoc} Mixes in {@code listAs}.
   *
   * @return hash of superclass plus {@code listAs}
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), listAs);
  }
}
