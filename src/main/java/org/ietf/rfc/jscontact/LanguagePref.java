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
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import jakarta.json.bind.annotation.JsonbTypeAdapter;
import org.ietf.rfc.jscontact.util.JsonbLocaleAdapter;

/**
 * Preferred language for contacting the entity associated with the Card
 * (RFC 9553 Section 2.3.4).
 * <p>
 * {@code @type} MUST be {@code "LanguagePref"} if set. {@code language} is
 * mandatory on the wire (RFC 5646 language tag, stored as {@link Locale}).
 * {@code contexts} is Section 1.5.1. {@code pref} is Section 1.5.3 among
 * languages of the same contexts (1–100, lower is more preferred). Stored on
 * {@link Card#getPreferredLanguages()} as {@code Id[LanguagePref]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class LanguagePref extends AbstractJsContactObject {

  /**
   * Preferred language (RFC 9553 Section 2.3.4). Mandatory. RFC 5646 language
   * tag stored as {@link Locale}; JSON-B uses {@code JsonbLocaleAdapter}.
   */
  @JsonbTypeAdapter(JsonbLocaleAdapter.class)
  private Locale language;
  /**
   * Contexts in which to use the language (RFC 9553 Section 1.5.1). Optional.
   */
  private Map<String, Boolean> contexts;
  /**
   * Preference among languages of the same contexts (RFC 9553 Section 1.5.3).
   * Optional. UnsignedInt 1–100; lower is more preferred.
   */
  private Integer pref;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "LanguagePref"}.
   */
  public LanguagePref() {
    super("LanguagePref");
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
   * Returns the preferred language (RFC 9553 Section 2.3.4).
   *
   * @return RFC 5646 tag as {@link Locale}; {@code null} if not yet set
   *         (invalid on the wire)
   */
  public Locale getLanguage() {
    return language;
  }

  /**
   * Replaces the preferred language (RFC 9553 Section 2.3.4).
   *
   * @param language RFC 5646 tag as {@link Locale}; {@code null} clears the
   *                 field (invalid on the wire)
   */
  public void setLanguage(Locale language) {
    this.language = language;
  }
  /**
   * Returns language contexts (RFC 9553 Section 1.5.1).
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
   * Replaces language contexts (RFC 9553 Section 1.5.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  /**
   * Returns preference among languages of the same contexts (RFC 9553 Section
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
   * {@inheritDoc} Also compares {@code language}, {@code contexts}, and
   * {@code pref}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the three LanguagePref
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
    LanguagePref other = (LanguagePref) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(language, other.language)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref);
  }

  /**
   * {@inheritDoc} Mixes in {@code language}, {@code contexts}, and
   * {@code pref}.
   *
   * @return hash of superclass plus the three LanguagePref fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), language, contexts, pref);
  }
}
