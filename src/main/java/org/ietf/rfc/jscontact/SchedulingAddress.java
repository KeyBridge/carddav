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
 * Scheduling address by which the entity may receive calendar scheduling
 * invitations (RFC 9553 Section 2.4.2).
 * <p>
 * {@code @type} MUST be {@code "SchedulingAddress"} if set. Not a
 * {@link AbstractResource}: it has {@code uri}, {@code contexts},
 * {@code pref}, and {@code label} but not Resource {@code kind} or
 * {@code mediaType}. {@code uri} is mandatory on the wire (RFC 3986 URI).
 * {@code contexts} is Section 1.5.1. {@code pref} is Section 1.5.3.
 * {@code label} is Section 1.5.2. Stored on
 * {@link Card#getSchedulingAddresses()} as {@code Id[SchedulingAddress]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class SchedulingAddress extends AbstractJsContactObject {

  /**
   * Address to use for calendar scheduling (RFC 9553 Section 2.4.2).
   * Mandatory. RFC 3986 URI.
   */
  private String uri;
  /**
   * Contexts in which to use the scheduling address (RFC 9553 Section 1.5.1).
   * Optional.
   */
  private Map<String, Boolean> contexts;
  /**
   * Preference among scheduling addresses (RFC 9553 Section 1.5.3). Optional.
   * UnsignedInt 1–100; lower is more preferred.
   */
  private Integer pref;
  /**
   * Custom label for the scheduling address (RFC 9553 Section 1.5.2).
   * Optional.
   */
  private String label;

  /**
   * Default no-arg constructor. Sets {@code @type} to
   * {@code "SchedulingAddress"}.
   */
  public SchedulingAddress() {
    super("SchedulingAddress");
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
   * Returns the scheduling URI (RFC 9553 Section 2.4.2).
   *
   * @return RFC 3986 URI; {@code null} if not yet set (invalid on the wire)
   */
  public String getUri() {
    return uri;
  }

  /**
   * Replaces the scheduling URI (RFC 9553 Section 2.4.2).
   *
   * @param uri RFC 3986 URI; {@code null} clears the field (invalid on the
   *            wire)
   */
  public void setUri(String uri) {
    this.uri = uri;
  }
  /**
   * Returns scheduling contexts (RFC 9553 Section 1.5.1).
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
   * Replaces scheduling contexts (RFC 9553 Section 1.5.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  /**
   * Returns preference among scheduling addresses (RFC 9553 Section 1.5.3).
   *
   * @return UnsignedInt 1–100, lower more preferred; {@code null} means least
   *         preferred
   */
  public Integer getPref() {
    return pref;
  }

  /**
   * Replaces preference (RFC 9553 Section 1.5.3).
   *
   * @param pref UnsignedInt 1–100; {@code null} means least preferred
   */
  public void setPref(Integer pref) {
    this.pref = pref;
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
   * {@inheritDoc} Also compares {@code uri}, {@code contexts}, {@code pref},
   * and {@code label}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the four scheduling fields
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
    SchedulingAddress other = (SchedulingAddress) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(uri, other.uri)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref)
        && Objects.equals(label, other.label);
  }

  /**
   * {@inheritDoc} Mixes in the four scheduling fields.
   *
   * @return hash of superclass plus the four scheduling fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), uri, contexts, pref, label);
  }
}
