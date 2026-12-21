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
 * Common fields of the RFC 9553 Section 1.4.4 Resource data type.
 * <p>
 * A Resource identifies a URI-associated resource of the entity represented
 * by the Card. Concrete types are {@link Calendar} (Section 2.4.1),
 * {@link CryptoKey} (Section 2.6.1), {@link Directory} (Section 2.6.2),
 * {@link Link} (Section 2.6.3), and {@link Media} (Section 2.6.4).
 * {@link SchedulingAddress} is not a Resource.
 * <p>
 * {@code @type} MUST NOT be {@code "Resource"}; it MUST be the concrete type
 * name. {@code uri} is mandatory on the wire (RFC 3986 URI). This library has
 * no {@code uri} versus embedded-data union; embedded bits use a {@code data:}
 * URI. {@code pref} is RFC 9553 Section 1.5.3 (UnsignedInt 1–100, lower is
 * more preferred). {@code contexts} is Section 1.5.1. {@code label} is
 * Section 1.5.2. {@code mediaType} is the RFC 2046 media type of the resource
 * at {@code uri}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public abstract class AbstractResource extends AbstractJsContactObject {

  /**
   * Kind of the resource (RFC 9553 Section 1.4.4). Optional unless the
   * concrete type makes it mandatory. Allowed values are defined by
   * {@link Calendar}, {@link Directory}, {@link Link}, and {@link Media}.
   */
  private String kind;
  /**
   * Resource value (RFC 9553 Section 1.4.4). Mandatory on the wire. MUST be
   * an RFC 3986 URI. Embedded content uses a {@code data:} URI.
   */
  private String uri;
  /**
   * Media type of the resource identified by {@link #uri} (RFC 9553 Section
   * 1.4.4, RFC 2046). Optional.
   */
  private String mediaType;
  /**
   * Contexts in which to use this resource (RFC 9553 Section 1.5.1). Optional.
   * Keys are context tokens ({@code private}, {@code work}, or an extension);
   * each boolean value MUST be {@code true} on the wire.
   */
  private Map<String, Boolean> contexts;
  /**
   * Preference among resources of the same type (RFC 9553 Section 1.5.3).
   * Optional. UnsignedInt in the range 1–100; lower is more preferred. Unset
   * means least preferred.
   */
  private Integer pref;
  /**
   * Custom label for display (RFC 9553 Section 1.5.2). Optional.
   */
  private String label;

  /**
   * Default no-arg constructor. Does not set {@code @type}; concrete
   * subclasses must pass the resource type name, which MUST NOT be
   * {@code "Resource"} (RFC 9553 Section 1.4.4).
   */
  protected AbstractResource() {
  }

  /**
   * Sets {@code @type} to the concrete resource type name (RFC 9553 Section
   * 1.4.4). The value MUST NOT be {@code "Resource"}.
   *
   * @param type JSContact type {@code Calendar}, {@code CryptoKey},
   *             {@code Directory}, {@code Link}, or {@code Media}; never
   *             {@code "Resource"}
   */
  protected AbstractResource(String type) {
    super(type);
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
   * Returns the resource kind (RFC 9553 Section 1.4.4).
   *
   * @return kind token; {@code null} if unset
   */
  public String getKind() {
    return kind;
  }

  /**
   * Replaces the resource kind (RFC 9553 Section 1.4.4).
   *
   * @param kind kind token defined by the concrete type; {@code null} clears
   *             the field
   */
  public void setKind(String kind) {
    this.kind = kind;
  }

  /**
   * Returns the resource URI (RFC 9553 Section 1.4.4). Mandatory on the wire.
   *
   * @return RFC 3986 URI string; {@code null} if not yet set
   */
  public String getUri() {
    return uri;
  }

  /**
   * Replaces the resource URI (RFC 9553 Section 1.4.4).
   *
   * @param uri RFC 3986 URI, including {@code data:} for embedded bits;
   *            {@code null} clears the field (invalid on the wire)
   */
  public void setUri(String uri) {
    this.uri = uri;
  }

  /**
   * Returns the media type of {@link #getUri()} (RFC 9553 Section 1.4.4).
   *
   * @return RFC 2046 media type; {@code null} if unset
   */
  public String getMediaType() {
    return mediaType;
  }

  /**
   * Replaces the media type (RFC 9553 Section 1.4.4).
   *
   * @param mediaType RFC 2046 type; {@code null} clears the field
   */
  public void setMediaType(String mediaType) {
    this.mediaType = mediaType;
  }

  /**
   * Returns resource contexts (RFC 9553 Section 1.5.1).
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
   * Replaces resource contexts (RFC 9553 Section 1.5.1).
   *
   * @param contexts replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }

  /**
   * Returns preference among resources of the same type (RFC 9553 Section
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
   * {@inheritDoc} Also compares {@code kind}, {@code uri}, {@code mediaType},
   * {@code contexts}, {@code pref}, and {@code label}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when the superclass fields and the six Resource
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
    if (!super.equals(obj)) {
      return false;
    }
    AbstractResource other = (AbstractResource) obj;
    return Objects.equals(kind, other.kind)
        && Objects.equals(uri, other.uri)
        && Objects.equals(mediaType, other.mediaType)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref)
        && Objects.equals(label, other.label);
  }

  /**
   * {@inheritDoc} Mixes in {@code kind}, {@code uri}, {@code mediaType},
   * {@code contexts}, {@code pref}, and {@code label}.
   *
   * @return hash of superclass plus the six Resource fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), kind, uri, mediaType, contexts, pref, label);
  }
}
