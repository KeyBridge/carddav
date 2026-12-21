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
package org.ietf.rfc.vcard;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * One vCard 4 object as an ordered list of content-line properties (RFC 6350
 * Section 6).
 * <p>
 * RFC 6350 Section 3.3 ABNF places {@code BEGIN:VCARD}, {@code VERSION:4.0},
 * and {@code END:VCARD} outside the content-line list (Sections 6.1.1, 6.1.2,
 * and 6.7.9). This type stores only the properties; {@link org.ietf.rfc.vcard.util.VCardReader}
 * drops BEGIN/END/VERSION and {@link org.ietf.rfc.vcard.util.VCardWriter} always
 * emits them with VERSION immediately after BEGIN. Cardinality rules (FN is
 * required, Section 6.2.1) are not enforced here.
 * <p>
 * The property list is ordered and may contain multiple instances of the same
 * name (Section 3.3). Names are case-insensitive. Collection getters never
 * return {@code null}; they allocate an empty {@code ArrayList} when unset.
 * RFC 9554 additions (CREATED, GRAMGENDER, LANGUAGE, PRONOUNS, SOCIALPROFILE,
 * and the extra N/ADR components) appear as ordinary properties and structured
 * values on this list, not as a second type graph.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCard {

  /**
   * Content-line properties in document order (RFC 6350 Section 3.3).
   * <p>
   * Excludes BEGIN, END, and VERSION. Never exposed as {@code null} through
   * {@link #getProperties()}.
   */
  private List<VCardProperty> properties = new ArrayList<>();

  /**
   * Default no-arg constructor.
   */
  public VCard() {
  }

  /**
   * Appends one content line, preserving document order.
   * @param property required content line; must not be {@code null}
   */
  public void addProperty(VCardProperty property) {
    getProperties().add(property);
  }

  /**
   * Appends a TEXT content line with the given name and a single value.
   * <p>
   * The property's VALUE type is the RFC 6350 default for {@code name}
   * ({@link org.ietf.rfc.vcard.type.VCardValueType#defaultFor(String)}).
   * @param name  property name (RFC 6350 Section 3.3); case is preserved on the
   *              object, compared case-insensitively; may be {@code null}
   * @param value unescaped property value; may be {@code null} (stored as a
   *              {@code null} list element)
   */
  public void addProperty(String name, String value) {
    getProperties().add(new VCardProperty(name, value));
  }

  /**
   * All properties whose name equals {@code name}, in document order.
   * <p>
   * Matching is case-insensitive (RFC 6350 Section 3.3). The returned list is
   * a new collection; mutating it does not change this card.
   * @param name property name to match; {@code null} yields an empty list
   * @return matching properties; never {@code null}, possibly empty
   */
  public List<VCardProperty> properties(String name) {
    List<VCardProperty> found = new ArrayList<>();
    if (properties == null || name == null) {
      return found;
    }
    for (VCardProperty p : properties) {
      // RFC 6350 §3.3: property names are case-insensitive
      if (name.equalsIgnoreCase(p.getName())) {
        found.add(p);
      }
    }
    return found;
  }

  /**
   * First property with this name in document order, or {@code null} if none.
   * @param name property name to match; {@code null} yields {@code null}
   * @return the first match, or {@code null} when the list has no such name
   */
  public VCardProperty first(String name) {
    List<VCardProperty> found = properties(name);
    return found.isEmpty() ? null : found.get(0);
  }

  /**
   * First TEXT value of {@link #first(String)}, or {@code null} if that
   * property is absent or has no text values.
   * @param name property name to match; {@code null} yields {@code null}
   * @return {@link VCardProperty#textValue()} of the first match, or {@code null}
   */
  public String firstValue(String name) {
    VCardProperty p = first(name);
    return p == null ? null : p.textValue();
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Content-line properties in document order (RFC 6350 Section 3.3).
   * <p>
   * Never {@code null}. Allocates an empty {@code ArrayList} if the field is
   * unset. The returned list is live; callers may mutate it.
   * @return the ordered property list; never {@code null}
   */
  public List<VCardProperty> getProperties() {
    if (properties == null) {
      properties = new ArrayList<>();
    }
    return properties;
  }

  /**
   * Replaces the ordered property list.
   * @param properties new list in document order; {@code null} is stored, and
   *                   {@link #getProperties()} then allocates an empty
   *                   {@code ArrayList}
   */
  public void setProperties(List<VCardProperty> properties) {
    this.properties = properties;
  }
  //</editor-fold>

  /**
   * {@inheritDoc}
   * <p>
   * Two cards are equal when their ordered property lists are equal.
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    VCard other = (VCard) obj;
    return Objects.equals(properties, other.properties);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public int hashCode() {
    return Objects.hash(properties);
  }
}
