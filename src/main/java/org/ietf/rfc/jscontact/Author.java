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

import java.util.Objects;

/**
 * Author of a {@link Note} (RFC 9553 Section 2.8.3).
 * <p>
 * {@code @type} MUST be {@code "Author"} if set. At least one property other
 * than {@code @type} MUST be set. RFC 9553 defines Author only on
 * {@code notes.author}; {@link Anniversary} uses {@code place}, not Author.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Author extends AbstractJsContactObject {

  /**
   * Name of this author (RFC 9553 Section 2.8.3). Optional.
   */
  private String name;
  /**
   * URI that identifies the author (RFC 9553 Section 2.8.3). Optional.
   */
  private String uri;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Author"}.
   */
  public Author() {
    super("Author");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the author name (RFC 9553 Section 2.8.3).
   *
   * @return display name; {@code null} if unset
   */
  public String getName() {
    return name;
  }

  /**
   * Replaces the author name (RFC 9553 Section 2.8.3).
   *
   * @param name display name; {@code null} clears the field
   */
  public void setName(String name) {
    this.name = name;
  }
  /**
   * Returns the author URI (RFC 9553 Section 2.8.3).
   *
   * @return identifying URI; {@code null} if unset
   */
  public String getUri() {
    return uri;
  }

  /**
   * Replaces the author URI (RFC 9553 Section 2.8.3).
   *
   * @param uri identifying URI; {@code null} clears the field
   */
  public void setUri(String uri) {
    this.uri = uri;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code name} and {@code uri}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields, {@code name}, and {@code uri}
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
    Author other = (Author) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(name, other.name)
        && Objects.equals(uri, other.uri);
  }

  /**
   * {@inheritDoc} Mixes in {@code name} and {@code uri}.
   *
   * @return hash of superclass plus {@code name} and {@code uri}
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), name, uri);
  }
}
