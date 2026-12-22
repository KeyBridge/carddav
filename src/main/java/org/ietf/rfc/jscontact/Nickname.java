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
 * Nickname of the entity represented by the Card (RFC 9553 Section 2.2.2).
 * <p>
 * {@code @type} MUST be {@code "Nickname"} if set. {@code name} is mandatory
 * on the wire. {@code contexts} is RFC 9553 Section 1.5.1. {@code pref} is
 * Section 1.5.3 (UnsignedInt 1–100, lower is more preferred). Stored on
 * {@link Card#getNicknames()} as {@code Id[Nickname]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Nickname extends AbstractJsContactObject {

  /**
   * The nickname (RFC 9553 Section 2.2.2). Mandatory on the wire.
   */
  private String name;
  /**
   * Contexts in which to use the nickname (RFC 9553 Section 1.5.1). Optional.
   * Keys are context tokens; each boolean MUST be {@code true} on the wire.
   */
  private Map<String, Boolean> contexts;
  /**
   * Preference among nicknames (RFC 9553 Section 1.5.3). Optional.
   * UnsignedInt 1–100; lower is more preferred. Unset means least preferred.
   */
  private Integer pref;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Nickname"}.
   */
  public Nickname() {
    super("Nickname");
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
   * Returns the nickname (RFC 9553 Section 2.2.2).
   *
   * @return nickname text; {@code null} if not yet set (invalid on the wire)
   */
  public String getName() {
    return name;
  }

  /**
   * Replaces the nickname (RFC 9553 Section 2.2.2).
   *
   * @param name nickname text; {@code null} clears the field (invalid on the
   *             wire)
   */
  public void setName(String name) {
    this.name = name;
  }
  /**
   * Returns nickname contexts (RFC 9553 Section 1.5.1).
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
   * Replaces nickname contexts (RFC 9553 Section 1.5.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  /**
   * Returns preference among nicknames (RFC 9553 Section 1.5.3).
   *
   * @return UnsignedInt 1–100, lower more preferred; {@code null} means least
   *         preferred
   */
  public Integer getPref() {
    return pref;
  }

  /**
   * Replaces preference among nicknames (RFC 9553 Section 1.5.3).
   *
   * @param pref UnsignedInt 1–100; {@code null} means least preferred
   */
  public void setPref(Integer pref) {
    this.pref = pref;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code name}, {@code contexts}, and
   * {@code pref}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the three nickname fields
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
    Nickname other = (Nickname) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(name, other.name)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref);
  }

  /**
   * {@inheritDoc} Mixes in {@code name}, {@code contexts}, and {@code pref}.
   *
   * @return hash of superclass plus the three nickname fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), name, contexts, pref);
  }
}
