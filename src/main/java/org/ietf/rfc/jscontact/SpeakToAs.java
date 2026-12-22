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
 * How to address, speak to, or refer to the entity represented by the Card
 * (RFC 9553 Section 2.2.4).
 * <p>
 * {@code @type} MUST be {@code "SpeakToAs"} if set. At least one of
 * {@code grammaticalGender} and {@code pronouns} MUST be set. Grammatical
 * gender does not allow inferring gender identities or assigned sex.
 * Enumerated {@code grammaticalGender} values: {@code animate},
 * {@code common}, {@code feminine}, {@code inanimate}, {@code masculine},
 * {@code neuter}. {@code pronouns} is {@code Id[Pronouns]}. This is the Card
 * {@code speakToAs} property, not a map.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class SpeakToAs extends AbstractJsContactObject {

  /**
   * Grammatical gender for salutations and other constructs (RFC 9553 Section
   * 2.2.4). Optional, but at least one of this and {@link #pronouns} MUST be
   * set.
   */
  private String grammaticalGender;
  /**
   * Pronouns the contact chooses to use (RFC 9553 Section 2.2.4). Optional
   * {@code Id[Pronouns]} map.
   */
  private Map<String, Pronouns> pronouns;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "SpeakToAs"}.
   */
  public SpeakToAs() {
    super("SpeakToAs");
  }

  /**
   * True when {@code pronouns} is non-null and non-empty. Does not allocate.
   *
   * @return true when pronouns are present
   */
  public boolean hasPronouns() {
    return assigned(pronouns);
  }

  /**
   * Adds pronouns under a generated RFC 9553 Section 1.4.1 {@code Id}. Java
   * helper, not a wire field.
   *
   * @param value pronouns object; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addPronouns(Pronouns value) {
    // generated Id; not a wire field
    String id = org.ietf.rfc.jscontact.util.IdUtility.nextId();
    getPronouns().put(id, value);
    return id;
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns grammatical gender (RFC 9553 Section 2.2.4).
   *
   * @return enumerated gender token or extension; {@code null} if unset
   */
  public String getGrammaticalGender() {
    return grammaticalGender;
  }

  /**
   * Replaces grammatical gender (RFC 9553 Section 2.2.4).
   *
   * @param grammaticalGender enumerated token or extension; {@code null}
   *                          clears the field
   */
  public void setGrammaticalGender(String grammaticalGender) {
    this.grammaticalGender = grammaticalGender;
  }
  /**
   * Returns the pronouns map (RFC 9553 Section 2.2.4).
   *
   * @return mutable {@code Id[Pronouns]} map; never null
   */
  public Map<String, Pronouns> getPronouns() {
    // empty not null — callers mutate
    if (pronouns == null) {
      pronouns = new LinkedHashMap<>();
    }
    return pronouns;
  }

  /**
   * Replaces the pronouns map (RFC 9553 Section 2.2.4).
   *
   * @param pronouns replacement {@code Id[Pronouns]} map; {@code null} leaves
   *                 the field null until the next getter allocates an empty
   *                 map
   */
  public void setPronouns(Map<String, Pronouns> pronouns) {
    this.pronouns = pronouns;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code grammaticalGender} and {@code pronouns}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and both SpeakToAs fields are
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
    SpeakToAs other = (SpeakToAs) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(grammaticalGender, other.grammaticalGender)
        && Objects.equals(pronouns, other.pronouns);
  }

  /**
   * {@inheritDoc} Mixes in {@code grammaticalGender} and {@code pronouns}.
   *
   * @return hash of superclass plus both SpeakToAs fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), grammaticalGender, pronouns);
  }
}
