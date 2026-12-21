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
 * Email address at which to contact the entity represented by the Card
 * (RFC 9553 Section 2.3.1).
 * <p>
 * {@code @type} MUST be {@code "EmailAddress"} if set. {@code address} is
 * mandatory on the wire and MUST be an RFC 5322 Section 3.4.1
 * {@code addr-spec}. {@code contexts} is RFC 9553 Section 1.5.1.
 * {@code pref} is Section 1.5.3 (UnsignedInt 1–100, lower is more preferred).
 * {@code label} is Section 1.5.2. Stored on {@link Card#getEmails()} as
 * {@code Id[EmailAddress]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class EmailAddress extends AbstractJsContactObject {

  /**
   * Email address (RFC 9553 Section 2.3.1). Mandatory. RFC 5322
   * {@code addr-spec}.
   */
  private String address;
  /**
   * Contexts in which to use this email address (RFC 9553 Section 1.5.1).
   * Optional.
   */
  private Map<String, Boolean> contexts;
  /**
   * Preference among email addresses (RFC 9553 Section 1.5.3). Optional.
   * UnsignedInt 1–100; lower is more preferred. Unset means least preferred.
   */
  private Integer pref;
  /**
   * Custom label for display (RFC 9553 Section 1.5.2). Optional.
   */
  private String label;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "EmailAddress"}.
   */
  public EmailAddress() {
    super("EmailAddress");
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
   * Returns the email address (RFC 9553 Section 2.3.1).
   *
   * @return RFC 5322 {@code addr-spec}; {@code null} if not yet set (invalid
   *         on the wire)
   */
  public String getAddress() {
    return address;
  }

  /**
   * Replaces the email address (RFC 9553 Section 2.3.1).
   *
   * @param address RFC 5322 {@code addr-spec}; {@code null} clears the field
   *                (invalid on the wire)
   */
  public void setAddress(String address) {
    this.address = address;
  }
  /**
   * Returns email contexts (RFC 9553 Section 1.5.1).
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
   * Replaces email contexts (RFC 9553 Section 1.5.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  /**
   * Returns preference among email addresses (RFC 9553 Section 1.5.3).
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
   * {@inheritDoc} Also compares {@code address}, {@code contexts},
   * {@code pref}, and {@code label}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the four email fields are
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
    EmailAddress other = (EmailAddress) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(address, other.address)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref)
        && Objects.equals(label, other.label);
  }

  /**
   * {@inheritDoc} Mixes in {@code address}, {@code contexts}, {@code pref},
   * and {@code label}.
   *
   * @return hash of superclass plus the four email fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), address, contexts, pref, label);
  }
}
