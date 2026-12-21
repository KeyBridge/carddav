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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Name of the entity represented by the Card (RFC 9553 Section 2.2.1.1).
 * <p>
 * {@code @type} MUST be {@code "Name"} if set. {@code components} MUST be set
 * if {@code full} is not set; otherwise it SHOULD be set. The component list
 * MUST have at least one entry whose kind is not {@code separator}.
 * {@code isOrdered} default {@code false}: when {@code true},
 * {@code defaultSeparator} and {@code separator} components guide joining;
 * when {@code false}, separator components and {@code defaultSeparator} MUST
 * NOT be set. {@code sortAs} keys are NameComponent kind tokens.
 * {@code phoneticScript} and {@code phoneticSystem} apply to component
 * {@code phonetic} values (RFC 9553 Section 1.5.4). This is the Card
 * {@code name} property (Section 2.2.1), not a map.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Name extends AbstractJsContactObject {

  /**
   * Name components (RFC 9553 Section 2.2.1.1). Optional on the type, but
   * MUST be set if {@link #full} is not set. MUST contain at least one
   * non-separator component when present.
   */
  private List<NameComponent> components;
  /**
   * Whether {@link #components} are ordered (RFC 9553 Section 2.2.1.1).
   * Optional; default {@code false}.
   */
  private Boolean isOrdered;
  /**
   * Default separator inserted between component values when concatenating
   * (RFC 9553 Section 2.2.1.1). Optional. MUST NOT be set if
   * {@code isOrdered} is {@code false} or {@code components} is unset.
   */
  private String defaultSeparator;
  /**
   * Full name representation (RFC 9553 Section 2.2.1.1). Optional. MUST be
   * set if {@link #components} is not set.
   */
  private String full;
  /**
   * Lexicographic sort keys by name component type (RFC 9553 Section 2.2.1.1).
   * Optional. MUST NOT be set if {@code components} is unset. Each key MUST
   * be a valid NameComponent {@code kind} present in {@code components}.
   */
  private Map<String, String> sortAs;
  /**
   * Script of NameComponent {@code phonetic} values (RFC 9553 Section 1.5.4
   * and Section 2.2.1.1). Optional. RFC 5646 script subtag.
   */
  private String phoneticScript;
  /**
   * Phonetic system of NameComponent {@code phonetic} values (RFC 9553
   * Section 1.5.4). Optional. Enumerated: {@code ipa}, {@code jyut},
   * {@code piny}.
   */
  private String phoneticSystem;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Name"}.
   */
  public Name() {
    super("Name");
  }


  /**
   * Appends a component to {@link #getComponents()}. Java helper, not a wire
   * field.
   *
   * @param component component to add; {@code null} is stored as a null list
   *                  element
   */
  public void addComponent(NameComponent component) {
    getComponents().add(component);
  }

  /**
   * True when {@code components} is non-null and non-empty. Does not allocate.
   *
   * @return true when name components are present
   */
  public boolean hasComponents() {
    return assigned(components);
  }

  /**
   * True when {@code sortAs} is non-null and non-empty. Does not allocate.
   *
   * @return true when sort keys are present
   */
  public boolean hasSortAs() {
    return assigned(sortAs);
  }

  /**
   * Display string: {@link #full} if non-empty, otherwise components joined
   * with {@link #defaultSeparator} (space if unset). {@code separator}
   * components are inserted verbatim and suppress the default separator.
   * Java helper, not a wire field.
   *
   * @return {@code full}, the joined components, or {@code null} when both
   *         {@code full} is empty/unset and {@code components} is null or
   *         empty
   */
  public String displayName() {
    if (full != null && !full.isEmpty()) {
      return full;
    }
    if (components == null || components.isEmpty()) {
      return null;
    }
    String sep = defaultSeparator != null ? defaultSeparator : " ";
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < components.size(); i++) {
      NameComponent c = components.get(i);
      if (c == null || c.getValue() == null) {
        continue;
      }
      if ("separator".equals(c.getKind())) {
        sb.append(c.getValue());
      } else {
        if (sb.length() > 0 && (i == 0 || components.get(i - 1) == null
            || !"separator".equals(components.get(i - 1).getKind()))) {
          sb.append(sep);
        }
        sb.append(c.getValue());
      }
    }
    return sb.toString();
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns name components (RFC 9553 Section 2.2.1.1).
   *
   * @return mutable list; never null
   */
  public List<NameComponent> getComponents() {
    // empty not null — callers mutate
    if (components == null) {
      components = new ArrayList<>();
    }
    return components;
  }

  /**
   * Replaces name components (RFC 9553 Section 2.2.1.1).
   *
   * @param components replacement list; {@code null} leaves the field null
   *                   until the next getter allocates an empty list
   */
  public void setComponents(List<NameComponent> components) {
    this.components = components;
  }
  /**
   * Returns whether components are ordered (RFC 9553 Section 2.2.1.1).
   *
   * @return {@link Boolean#TRUE} if ordered; {@code null} means default
   *         {@code false}
   */
  public Boolean getIsOrdered() {
    return isOrdered;
  }

  /**
   * Replaces the ordered indicator (RFC 9553 Section 2.2.1.1).
   *
   * @param isOrdered {@code true} if ordered; {@code null} means default
   *                  {@code false}
   */
  public void setIsOrdered(Boolean isOrdered) {
    this.isOrdered = isOrdered;
  }
  /**
   * Returns the default component separator (RFC 9553 Section 2.2.1.1).
   *
   * @return separator string; {@code null} if unset
   */
  public String getDefaultSeparator() {
    return defaultSeparator;
  }

  /**
   * Replaces the default component separator (RFC 9553 Section 2.2.1.1).
   *
   * @param defaultSeparator separator; {@code null} clears the field
   */
  public void setDefaultSeparator(String defaultSeparator) {
    this.defaultSeparator = defaultSeparator;
  }
  /**
   * Returns the full name (RFC 9553 Section 2.2.1.1).
   *
   * @return full name; {@code null} if unset
   */
  public String getFull() {
    return full;
  }

  /**
   * Replaces the full name (RFC 9553 Section 2.2.1.1).
   *
   * @param full full name; {@code null} clears the field
   */
  public void setFull(String full) {
    this.full = full;
  }
  /**
   * Returns sort keys by component kind (RFC 9553 Section 2.2.1.1).
   *
   * @return mutable map of kind token to sort string; never null
   */
  public Map<String, String> getSortAs() {
    // empty not null — callers mutate
    if (sortAs == null) {
      sortAs = new LinkedHashMap<>();
    }
    return sortAs;
  }

  /**
   * Replaces sort keys (RFC 9553 Section 2.2.1.1).
   *
   * @param sortAs replacement map; {@code null} leaves the field null until
   *               the next getter allocates an empty map
   */
  public void setSortAs(Map<String, String> sortAs) {
    this.sortAs = sortAs;
  }
  /**
   * Returns the phonetic script subtag (RFC 9553 Section 1.5.4).
   *
   * @return RFC 5646 script subtag; {@code null} if unset
   */
  public String getPhoneticScript() {
    return phoneticScript;
  }

  /**
   * Replaces the phonetic script subtag (RFC 9553 Section 1.5.4).
   *
   * @param phoneticScript RFC 5646 script subtag; {@code null} clears the
   *                       field
   */
  public void setPhoneticScript(String phoneticScript) {
    this.phoneticScript = phoneticScript;
  }
  /**
   * Returns the phonetic system (RFC 9553 Section 1.5.4).
   *
   * @return {@code ipa}, {@code jyut}, {@code piny}, or an extension;
   *         {@code null} if unset
   */
  public String getPhoneticSystem() {
    return phoneticSystem;
  }

  /**
   * Replaces the phonetic system (RFC 9553 Section 1.5.4).
   *
   * @param phoneticSystem enumerated system or extension; {@code null} clears
   *                       the field
   */
  public void setPhoneticSystem(String phoneticSystem) {
    this.phoneticSystem = phoneticSystem;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares components, order, separator, full, sortAs,
   * and phonetic fields.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the seven Name fields are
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
    Name other = (Name) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(components, other.components)
        && Objects.equals(isOrdered, other.isOrdered)
        && Objects.equals(defaultSeparator, other.defaultSeparator)
        && Objects.equals(full, other.full)
        && Objects.equals(sortAs, other.sortAs)
        && Objects.equals(phoneticScript, other.phoneticScript)
        && Objects.equals(phoneticSystem, other.phoneticSystem);
  }

  /**
   * {@inheritDoc} Mixes in the seven Name fields.
   *
   * @return hash of superclass plus the seven Name fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), components, isOrdered, defaultSeparator, full, sortAs, phoneticScript, phoneticSystem);
  }
}
