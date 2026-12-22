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
 * Pronouns the contact chooses to use for themselves (RFC 9553 Section
 * 2.2.4).
 * <p>
 * {@code @type} MUST be {@code "Pronouns"} if set. {@code pronouns} is
 * mandatory on the wire; any value or form is allowed (e.g. {@code she/her},
 * {@code they/them/theirs}). The value MAY be overridden in Card
 * {@code localizations} (Section 2.7.1). {@code contexts} is Section 1.5.1.
 * {@code pref} is Section 1.5.3 among pronouns in the same context (1–100,
 * lower is more preferred). Stored on {@link SpeakToAs#getPronouns()} as
 * {@code Id[Pronouns]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Pronouns extends AbstractJsContactObject {

  /**
   * The pronouns (RFC 9553 Section 2.2.4). Mandatory. Any free-text form.
   */
  private String pronouns;
  /**
   * Contexts in which to use the pronouns (RFC 9553 Section 1.5.1). Optional.
   */
  private Map<String, Boolean> contexts;
  /**
   * Preference among pronouns in the same context (RFC 9553 Section 1.5.3).
   * Optional. UnsignedInt 1–100; lower is more preferred.
   */
  private Integer pref;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Pronouns"}.
   */
  public Pronouns() {
    super("Pronouns");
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
   * Returns the pronouns string (RFC 9553 Section 2.2.4).
   *
   * @return pronouns text; {@code null} if not yet set (invalid on the wire)
   */
  public String getPronouns() {
    return pronouns;
  }

  /**
   * Replaces the pronouns string (RFC 9553 Section 2.2.4).
   *
   * @param pronouns any form; {@code null} clears the field (invalid on the
   *                 wire)
   */
  public void setPronouns(String pronouns) {
    this.pronouns = pronouns;
  }
  /**
   * Returns pronoun contexts (RFC 9553 Section 1.5.1).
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
   * Replaces pronoun contexts (RFC 9553 Section 1.5.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  /**
   * Returns preference among pronouns in the same context (RFC 9553 Section
   * 1.5.3).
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
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code pronouns}, {@code contexts}, and
   * {@code pref}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the three Pronouns fields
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
    Pronouns other = (Pronouns) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(pronouns, other.pronouns)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref);
  }

  /**
   * {@inheritDoc} Mixes in {@code pronouns}, {@code contexts}, and
   * {@code pref}.
   *
   * @return hash of superclass plus the three Pronouns fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), pronouns, contexts, pref);
  }
}
