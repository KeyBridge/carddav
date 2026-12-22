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
 * Online service associated with the entity represented by the Card (RFC 9553
 * Section 2.3.2), such as messaging or social media.
 * <p>
 * {@code @type} MUST be {@code "OnlineService"} if set. At least {@code uri}
 * or {@code user} MUST be set. {@code service} names MAY keep website
 * capitalization but MUST be compared case-insensitively. {@code uri} MUST be
 * an RFC 3986 URI when set. {@code user} is free text; {@code service} SHOULD
 * be set when {@code user} is set. {@code contexts} is Section 1.5.1.
 * {@code pref} is Section 1.5.3. {@code label} is Section 1.5.2. Stored on
 * {@link Card#getOnlineServices()} as {@code Id[OnlineService]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class OnlineService extends AbstractJsContactObject {

  /**
   * Name of the online service or protocol (RFC 9553 Section 2.3.2). Optional.
   * Compared case-insensitively.
   */
  private String service;
  /**
   * Identifier of the entity at the service (RFC 9553 Section 2.3.2).
   * Optional. RFC 3986 URI. At least one of {@code uri} and {@link #user}
   * MUST be set.
   */
  private String uri;
  /**
   * Name of the entity at the service (RFC 9553 Section 2.3.2). Optional
   * free text. {@link #service} SHOULD be set when this is set.
   */
  private String user;
  /**
   * Contexts in which to use the service (RFC 9553 Section 1.5.1). Optional.
   */
  private Map<String, Boolean> contexts;
  /**
   * Preference among services (RFC 9553 Section 1.5.3). Optional. UnsignedInt
   * 1–100; lower is more preferred.
   */
  private Integer pref;
  /**
   * Custom label for display (RFC 9553 Section 1.5.2). Optional.
   */
  private String label;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "OnlineService"}.
   */
  public OnlineService() {
    super("OnlineService");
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
   * Returns the service or protocol name (RFC 9553 Section 2.3.2).
   *
   * @return service name; {@code null} if unset
   */
  public String getService() {
    return service;
  }

  /**
   * Replaces the service or protocol name (RFC 9553 Section 2.3.2).
   *
   * @param service service name; {@code null} clears the field
   */
  public void setService(String service) {
    this.service = service;
  }
  /**
   * Returns the service URI (RFC 9553 Section 2.3.2).
   *
   * @return RFC 3986 URI; {@code null} if unset
   */
  public String getUri() {
    return uri;
  }

  /**
   * Replaces the service URI (RFC 9553 Section 2.3.2).
   *
   * @param uri RFC 3986 URI; {@code null} clears the field
   */
  public void setUri(String uri) {
    this.uri = uri;
  }
  /**
   * Returns the user name at the service (RFC 9553 Section 2.3.2).
   *
   * @return free-text user name; {@code null} if unset
   */
  public String getUser() {
    return user;
  }

  /**
   * Replaces the user name at the service (RFC 9553 Section 2.3.2).
   *
   * @param user free-text user name; {@code null} clears the field
   */
  public void setUser(String user) {
    this.user = user;
  }
  /**
   * Returns service contexts (RFC 9553 Section 1.5.1).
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
   * Replaces service contexts (RFC 9553 Section 1.5.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  /**
   * Returns preference among services (RFC 9553 Section 1.5.3).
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
   * {@inheritDoc} Also compares {@code service}, {@code uri}, {@code user},
   * {@code contexts}, {@code pref}, and {@code label}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the six service fields are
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
    OnlineService other = (OnlineService) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(service, other.service)
        && Objects.equals(uri, other.uri)
        && Objects.equals(user, other.user)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref)
        && Objects.equals(label, other.label);
  }

  /**
   * {@inheritDoc} Mixes in the six service fields.
   *
   * @return hash of superclass plus the six service fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), service, uri, user, contexts, pref, label);
  }
}
