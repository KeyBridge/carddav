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
 * One vCard property parameter, possibly multi-valued (RFC 6350 Section 5).
 * <p>
 * Parameters carry meta-information about a property or its value:
 * {@code param = name "=" param-value *("," param-value)}. Names are
 * case-insensitive (Section 3.3). Values that contain {@code :}, {@code ;},
 * or {@code ,} MUST be quoted on the wire; DQUOTE itself is forbidden in the
 * raw value and is encoded with RFC 6868 {@code ^'}. Unknown {@code x-} and
 * IANA parameters MUST be ignored by applications that do not recognize them
 * (Section 5) but are retained on this object for round-trip.
 * <p>
 * RFC 6350 Section 5 names: LANGUAGE (5.1), VALUE (5.2), PREF (5.3), ALTID
 * (5.4), PID (5.5), TYPE (5.6), MEDIATYPE (5.7), CALSCALE (5.8), SORT-AS
 * (5.9), GEO (5.10), TZ (5.11). RFC 9554 Section 4 adds AUTHOR, AUTHOR-NAME,
 * CREATED, DERIVED, LABEL, PHONETIC, PROP-ID, SCRIPT, SERVICE-TYPE, and
 * USERNAME. This type does not enumerate those names; any token is stored.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardParameter {

  /**
   * Parameter name (RFC 6350 Section 3.3 {@code iana-token} / {@code x-name}).
   * <p>
   * Case is preserved as stored; comparison is case-insensitive. {@code null}
   * until set.
   */
  private String name;
  /**
   * Parameter values in comma-list order (RFC 6350 Section 5).
   * <p>
   * A single-valued parameter has one element. Never exposed as {@code null}
   * through {@link #getValues()}.
   */
  private List<String> values = new ArrayList<>();

  /**
   * Default no-arg constructor.
   */
  public VCardParameter() {
  }

  /**
   * Parameter with a single value.
   * @param name  parameter name; may be {@code null}
   * @param value first value, already unescaped; may be {@code null} (stored as
   *              a {@code null} list element)
   */
  public VCardParameter(String name, String value) {
    this.name = name;
    this.values.add(value);
  }

  /**
   * Appends one value to a multi-valued parameter (RFC 6350 Section 5).
   * @param value next comma-list element; may be {@code null}
   */
  public void addValue(String value) {
    getValues().add(value);
  }

  /**
   * First parameter value, or {@code null} if {@code values} is empty.
   * @return {@code values.get(0)}, or {@code null} when there is no value
   */
  public String firstValue() {
    return values == null || values.isEmpty() ? null : values.get(0);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Parameter name as stored.
   * @return name token; may be {@code null}
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the parameter name. Case is preserved; lookups are case-insensitive.
   * @param name RFC 6350 or RFC 9554 token, or extension; may be {@code null}
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Parameter values in comma-list order (RFC 6350 Section 5).
   * <p>
   * Never {@code null}. Allocates an empty {@code ArrayList} if the field is
   * unset. The returned list is live.
   * @return value list; never {@code null}
   */
  public List<String> getValues() {
    if (values == null) {
      values = new ArrayList<>();
    }
    return values;
  }

  /**
   * Replaces the value list.
   * @param values decoded values in comma-list order; {@code null} is stored,
   *               and {@link #getValues()} then allocates an empty
   *               {@code ArrayList}
   */
  public void setValues(List<String> values) {
    this.values = values;
  }
  //</editor-fold>

  /**
   * {@inheritDoc}
   * <p>
   * Two parameters are equal when name and value lists are equal.
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    VCardParameter other = (VCardParameter) obj;
    return Objects.equals(name, other.name) && Objects.equals(values, other.values);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public int hashCode() {
    return Objects.hash(name, values);
  }
}
