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
 * Postal address or geographic location of the entity represented by the Card
 * (RFC 9553 Section 2.5.1.1).
 * <p>
 * {@code @type} MUST be {@code "Address"} if set. At least one of
 * {@code components}, {@code coordinates}, {@code countryCode}, {@code full},
 * or {@code timeZone} MUST be set. When {@code components} is set it MUST
 * have at least one entry whose kind is not {@code separator}.
 * {@code isOrdered} default {@code false}: when {@code true},
 * {@code defaultSeparator} and {@code separator} components guide joining;
 * when {@code false}, separator components and {@code defaultSeparator} MUST
 * NOT be set. Address-specific context keys in addition to Section 1.5.1:
 * {@code billing}, {@code delivery}. {@code pref} is Section 1.5.3.
 * Stored on {@link Card#getAddresses()} as {@code Id[Address]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Address extends AbstractJsContactObject {

  /**
   * Address components (RFC 9553 Section 2.5.1.1). Optional. MUST contain at
   * least one non-separator component when present.
   */
  private List<AddressComponent> components;
  /**
   * Whether {@link #components} are ordered (RFC 9553 Section 2.5.1.1).
   * Optional; default {@code false}.
   */
  private Boolean isOrdered;
  /**
   * ISO 3166-1 Alpha-2 country code (RFC 9553 Section 2.5.1.1). Optional.
   */
  private String countryCode;
  /**
   * {@code geo:} URI for the address (RFC 9553 Section 2.5.1.1, RFC 5870).
   * Optional.
   */
  private String coordinates;
  /**
   * IANA Time Zone Database name of the address (RFC 9553 Section 2.5.1.1).
   * Optional.
   */
  private String timeZone;
  /**
   * Contexts in which to use this address (RFC 9553 Section 2.5.1.1 and
   * Section 1.5.1). Optional. Boolean values MUST be {@code true}. Extra keys:
   * {@code billing}, {@code delivery}.
   */
  private Map<String, Boolean> contexts;
  /**
   * Full address including street, region, or country (RFC 9553 Section
   * 2.5.1.1). Optional. Defines an address when individual components are
   * unknown.
   */
  private String full;
  /**
   * Default separator inserted between component values when concatenating
   * (RFC 9553 Section 2.5.1.1). Optional. MUST NOT be set if
   * {@code isOrdered} is {@code false} or {@code components} is unset.
   */
  private String defaultSeparator;
  /**
   * Preference among addresses (RFC 9553 Section 1.5.3). Optional.
   * UnsignedInt 1–100; lower is more preferred.
   */
  private Integer pref;
  /**
   * Script of AddressComponent {@code phonetic} values (RFC 9553 Section
   * 1.5.4). Optional. RFC 5646 script subtag.
   */
  private String phoneticScript;
  /**
   * Phonetic system of AddressComponent {@code phonetic} values (RFC 9553
   * Section 1.5.4). Optional. Enumerated: {@code ipa}, {@code jyut},
   * {@code piny}.
   */
  private String phoneticSystem;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Address"}.
   */
  public Address() {
    super("Address");
  }


  /**
   * Appends a component to {@link #getComponents()}. Java helper, not a wire
   * field.
   *
   * @param component component to add; {@code null} is stored as a null list
   *                  element
   */
  public void addComponent(AddressComponent component) {
    getComponents().add(component);
  }

  /**
   * True when {@code components} is non-null and non-empty. Does not allocate.
   *
   * @return true when address components are present
   */
  public boolean hasComponents() {
    return assigned(components);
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
   * Returns address components (RFC 9553 Section 2.5.1.1).
   *
   * @return mutable list; never null
   */
  public List<AddressComponent> getComponents() {
    // empty not null — callers mutate
    if (components == null) {
      components = new ArrayList<>();
    }
    return components;
  }

  /**
   * Replaces address components (RFC 9553 Section 2.5.1.1).
   *
   * @param components replacement list; {@code null} leaves the field null
   *                   until the next getter allocates an empty list
   */
  public void setComponents(List<AddressComponent> components) {
    this.components = components;
  }
  /**
   * Returns whether components are ordered (RFC 9553 Section 2.5.1.1).
   *
   * @return {@link Boolean#TRUE} if ordered; {@code null} means default
   *         {@code false}
   */
  public Boolean getIsOrdered() {
    return isOrdered;
  }

  /**
   * Replaces the ordered indicator (RFC 9553 Section 2.5.1.1).
   *
   * @param isOrdered {@code true} if ordered; {@code null} means default
   *                  {@code false}
   */
  public void setIsOrdered(Boolean isOrdered) {
    this.isOrdered = isOrdered;
  }
  /**
   * Returns the Alpha-2 country code (RFC 9553 Section 2.5.1.1).
   *
   * @return ISO 3166-1 Alpha-2 code; {@code null} if unset
   */
  public String getCountryCode() {
    return countryCode;
  }

  /**
   * Replaces the Alpha-2 country code (RFC 9553 Section 2.5.1.1).
   *
   * @param countryCode ISO 3166-1 Alpha-2 code; {@code null} clears the field
   */
  public void setCountryCode(String countryCode) {
    this.countryCode = countryCode;
  }
  /**
   * Returns the {@code geo:} URI (RFC 9553 Section 2.5.1.1).
   *
   * @return RFC 5870 {@code geo:} URI; {@code null} if unset
   */
  public String getCoordinates() {
    return coordinates;
  }

  /**
   * Replaces the {@code geo:} URI (RFC 9553 Section 2.5.1.1).
   *
   * @param coordinates RFC 5870 {@code geo:} URI; {@code null} clears the
   *                    field
   */
  public void setCoordinates(String coordinates) {
    this.coordinates = coordinates;
  }
  /**
   * Returns the IANA time zone name (RFC 9553 Section 2.5.1.1).
   *
   * @return Time Zone Database name; {@code null} if unset
   */
  public String getTimeZone() {
    return timeZone;
  }

  /**
   * Replaces the IANA time zone name (RFC 9553 Section 2.5.1.1).
   *
   * @param timeZone Time Zone Database name; {@code null} clears the field
   */
  public void setTimeZone(String timeZone) {
    this.timeZone = timeZone;
  }
  /**
   * Returns address contexts (RFC 9553 Section 2.5.1.1).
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
   * Replaces address contexts (RFC 9553 Section 2.5.1.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  /**
   * Returns the full address (RFC 9553 Section 2.5.1.1).
   *
   * @return full address text; {@code null} if unset
   */
  public String getFull() {
    return full;
  }

  /**
   * Replaces the full address (RFC 9553 Section 2.5.1.1).
   *
   * @param full full address text; {@code null} clears the field
   */
  public void setFull(String full) {
    this.full = full;
  }
  /**
   * Returns the default component separator (RFC 9553 Section 2.5.1.1).
   *
   * @return separator string; {@code null} if unset
   */
  public String getDefaultSeparator() {
    return defaultSeparator;
  }

  /**
   * Replaces the default component separator (RFC 9553 Section 2.5.1.1).
   *
   * @param defaultSeparator separator; {@code null} clears the field
   */
  public void setDefaultSeparator(String defaultSeparator) {
    this.defaultSeparator = defaultSeparator;
  }
  /**
   * Returns preference among addresses (RFC 9553 Section 1.5.3).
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
   * {@inheritDoc} Also compares components, order, country, coordinates,
   * time zone, contexts, full, separator, pref, and phonetic fields.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the eleven Address fields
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
    Address other = (Address) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(components, other.components)
        && Objects.equals(isOrdered, other.isOrdered)
        && Objects.equals(countryCode, other.countryCode)
        && Objects.equals(coordinates, other.coordinates)
        && Objects.equals(timeZone, other.timeZone)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(full, other.full)
        && Objects.equals(defaultSeparator, other.defaultSeparator)
        && Objects.equals(pref, other.pref)
        && Objects.equals(phoneticScript, other.phoneticScript)
        && Objects.equals(phoneticSystem, other.phoneticSystem);
  }

  /**
   * {@inheritDoc} Mixes in the eleven Address fields.
   *
   * @return hash of superclass plus the eleven Address fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), components, isOrdered, countryCode, coordinates, timeZone, contexts, full, defaultSeparator, pref, phoneticScript, phoneticSystem);
  }
}
