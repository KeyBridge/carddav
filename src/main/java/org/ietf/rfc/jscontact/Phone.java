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
 * Phone number by which to contact the entity represented by the Card
 * (RFC 9553 Section 2.3.3).
 * <p>
 * {@code @type} MUST be {@code "Phone"} if set. {@code number} is mandatory
 * on the wire: a URI (typically {@code tel} RFC 3966 or {@code sip} RFC 3261)
 * or free text. {@code features} is {@code String[Boolean]}; each boolean
 * MUST be {@code true}. Enumerated feature keys: {@code mobile},
 * {@code voice}, {@code text}, {@code video}, {@code main-number},
 * {@code textphone}, {@code fax}, {@code pager}. {@code contexts} is
 * Section 1.5.1. {@code pref} is Section 1.5.3. {@code label} is Section
 * 1.5.2. Stored on {@link Card#getPhones()} as {@code Id[Phone]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Phone extends AbstractJsContactObject {

  /**
   * Phone number as URI or free text (RFC 9553 Section 2.3.3). Mandatory.
   */
  private String number;
  /**
   * Contact features this number may be used for (RFC 9553 Section 2.3.3).
   * Optional. Keys are method types; each value MUST be {@code true}.
   */
  private Map<String, Boolean> features;
  /**
   * Contexts in which to use the number (RFC 9553 Section 1.5.1). Optional.
   */
  private Map<String, Boolean> contexts;
  /**
   * Preference among numbers (RFC 9553 Section 1.5.3). Optional. UnsignedInt
   * 1–100; lower is more preferred.
   */
  private Integer pref;
  /**
   * Custom label for display (RFC 9553 Section 1.5.2). Optional.
   */
  private String label;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Phone"}.
   */
  public Phone() {
    super("Phone");
  }

  /**
   * True when {@code features} is non-null and non-empty. Does not allocate.
   *
   * @return true when features are present
   */
  public boolean hasFeatures() {
    return assigned(features);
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
   * Returns the phone number (RFC 9553 Section 2.3.3).
   *
   * @return URI or free text; {@code null} if not yet set (invalid on the
   *         wire)
   */
  public String getNumber() {
    return number;
  }

  /**
   * Replaces the phone number (RFC 9553 Section 2.3.3).
   *
   * @param number URI or free text; {@code null} clears the field (invalid on
   *               the wire)
   */
  public void setNumber(String number) {
    this.number = number;
  }
  /**
   * Returns phone features (RFC 9553 Section 2.3.3).
   *
   * @return mutable map of feature token to {@link Boolean#TRUE}; never null
   */
  public Map<String, Boolean> getFeatures() {
    // empty not null — callers mutate
    if (features == null) {
      features = new LinkedHashMap<>();
    }
    return features;
  }

  /**
   * Replaces phone features (RFC 9553 Section 2.3.3).
   *
   * @param features replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setFeatures(Map<String, Boolean> features) {
    this.features = features;
  }
  /**
   * Returns phone contexts (RFC 9553 Section 1.5.1).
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
   * Replaces phone contexts (RFC 9553 Section 1.5.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  /**
   * Returns preference among numbers (RFC 9553 Section 1.5.3).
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
   * {@inheritDoc} Also compares {@code number}, {@code features},
   * {@code contexts}, {@code pref}, and {@code label}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the five phone fields are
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
    Phone other = (Phone) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(number, other.number)
        && Objects.equals(features, other.features)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref)
        && Objects.equals(label, other.label);
  }

  /**
   * {@inheritDoc} Mixes in the five phone fields.
   *
   * @return hash of superclass plus the five phone fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), number, features, contexts, pref, label);
  }
}
