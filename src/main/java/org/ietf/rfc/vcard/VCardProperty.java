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

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.ietf.rfc.vcard.type.VCardValueType;

/**
 * One vCard content line: optional group, name, parameters, and value (RFC 6350
 * Section 3.3).
 * <p>
 * ABNF: {@code contentline = [group "."] name *(";" param) ":" value CRLF}.
 * Group and name are case-insensitive. The VALUE parameter (Section 5.2)
 * identifies the data type; when absent, codecs use
 * {@link VCardValueType#defaultFor(String)}.
 * <p>
 * The value is stored in one of several typed slots, not as a single
 * {@code String}: comma-separated TEXT (and similar) in {@code textValues};
 * semicolon-separated structured values (N, ADR, and other compound
 * properties) in {@code structuredValues}; a complete TIMESTAMP as
 * {@link Instant}; a complete DATE as {@link LocalDate}; an incomplete
 * DATE-AND-OR-TIME as {@link DateAndOrTime} (Section 4.3.4). RFC 9554
 * Section 2.1 ADR has 18 components; Section 2.2 N has 7. Missing components
 * remain empty list slots so position is preserved (RFC 6350 Section 6.3.1).
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardProperty {

  /**
   * Optional group token left of the {@code '.'} (RFC 6350 Section 3.3).
   * <p>
   * Grouping is a display convention only; implementations that do not
   * understand it MAY strip the prefix. {@code null} when the line has no group.
   */
  private String group;
  /**
   * Property name (RFC 6350 Section 3.3 {@code name} production).
   * <p>
   * Case is preserved as stored; comparison is case-insensitive. IANA tokens
   * and {@code x-} experimental names are both allowed.
   */
  private String name;
  /**
   * Property parameters in appearance order (RFC 6350 Section 5).
   * <p>
   * Includes RFC 9554 Section 4 parameters. Never exposed as {@code null}
   * through {@link #getParameters()}.
   */
  private List<VCardParameter> parameters = new ArrayList<>();
  /**
   * VALUE type token (RFC 6350 Section 5.2), such as {@link VCardValueType#TEXT}.
   * <p>
   * Lowercase RFC spelling when set by the codecs. Unknown tokens are kept as
   * given so they survive round-trip. {@code null} until a constructor, factory,
   * or reader fills it.
   */
  private String valueType;
  /**
   * Unstructured value list: one element per comma-separated TEXT (RFC 6350
   * Sections 3.4 and 4.1).
   * <p>
   * Also used for URI and other non-structured types after unescaping. Never
   * exposed as {@code null} through {@link #getTextValues()}.
   */
  private List<String> textValues = new ArrayList<>();
  /**
   * Structured compound value (RFC 6350 Section 3.4): outer list is
   * semicolon-separated components; each inner list is comma-separated values
   * within that component.
   * <p>
   * Used for N (RFC 9554 Section 2.2, seven components), ADR (RFC 9554
   * Section 2.1, eighteen components), ORG (RFC 6350 Section 6.6.4), GENDER
   * (Section 6.2.7), and CLIENTPIDMAP (Section 6.7.7). {@code null} until
   * first {@link #getStructuredValues()} or a setter/reader fills it.
   */
  private List<List<String>> structuredValues;
  /**
   * Complete TIMESTAMP as {@link Instant} (RFC 6350 Section 4.3.5).
   * <p>
   * {@code null} when the value is not a complete timestamp. Incomplete
   * date-and-or-time uses {@link #getDateAndOrTime()} instead.
   */
  private Instant timestampValue;
  /**
   * Complete calendar DATE as {@link LocalDate} (RFC 6350 Section 4.3.1).
   * <p>
   * {@code null} when the date is truncated or reduced. Incomplete forms stay
   * on {@link #getDateAndOrTime()}.
   */
  private LocalDate dateValue;
  /**
   * Incomplete DATE-AND-OR-TIME (RFC 6350 Section 4.3.4).
   * <p>
   * {@code null} when the value is a complete DATE ({@link #getDateValue()}), a
   * complete TIMESTAMP ({@link #getTimestampValue()}), or not a date type.
   */
  private DateAndOrTime dateAndOrTime;

  /**
   * Default no-arg constructor.
   */
  public VCardProperty() {
  }

  /**
   * Property with a single text value and the default VALUE type for
   * {@code name} (RFC 6350 Section 5.2).
   * @param name  property name; may be {@code null} (VALUE then defaults to TEXT)
   * @param value first text value; may be {@code null} (stored as a {@code null}
   *              list element)
   */
  public VCardProperty(String name, String value) {
    this.name = name;
    this.valueType = VCardValueType.defaultFor(name);
    this.textValues.add(value);
  }

  /**
   * Factory that forces VALUE={@code text} regardless of the property-name
   * default (RFC 6350 Section 4.1).
   * @param name  property name; may be {@code null}
   * @param value first text value; may be {@code null}
   * @return a new property; never {@code null}
   */
  public static VCardProperty text(String name, String value) {
    VCardProperty p = new VCardProperty();
    p.name = name;
    p.valueType = VCardValueType.TEXT;
    p.textValues.add(value);
    return p;
  }

  /**
   * Appends one parameter, preserving order (RFC 6350 Section 5).
   * @param parameter required parameter; must not be {@code null}
   */
  public void addParameter(VCardParameter parameter) {
    getParameters().add(parameter);
  }

  /**
   * Appends a single-valued parameter with this name and value.
   * @param name  parameter name (case-insensitive on lookup); may be {@code null}
   * @param value first parameter value; may be {@code null}
   */
  public void addParameter(String name, String value) {
    getParameters().add(new VCardParameter(name, value));
  }

  /**
   * First value of the first parameter whose name matches, or {@code null}.
   * <p>
   * Matching is case-insensitive (RFC 6350 Section 3.3). Multi-valued
   * parameters expose only {@link VCardParameter#firstValue()} here; use
   * {@link #getParameters()} for the rest.
   * @param name parameter name to match; {@code null} yields {@code null}
   * @return first matching parameter value, or {@code null} if none
   */
  public String parameter(String name) {
    if (parameters == null || name == null) {
      return null;
    }
    for (VCardParameter p : parameters) {
      // RFC 6350 §3.3: parameter names are case-insensitive
      if (p.getName() != null && p.getName().equalsIgnoreCase(name)) {
        return p.firstValue();
      }
    }
    return null;
  }

  /**
   * First unstructured text value, or {@code null} if {@code textValues} is
   * empty.
   * @return {@code textValues.get(0)}, or {@code null} when there is no text value
   */
  public String textValue() {
    return textValues == null || textValues.isEmpty() ? null : textValues.get(0);
  }

  /**
   * Property name in {@link Locale#ROOT} upper case, for comparisons.
   * <p>
   * RFC 6350 Section 3.3 recommends upper-case names on output; writers use
   * this form. {@code null} when {@link #getName()} is {@code null}.
   * @return upper-case name, or {@code null} if the name is unset
   */
  public String nameUpper() {
    return name == null ? null : name.toUpperCase(Locale.ROOT);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Optional group prefix (RFC 6350 Section 3.3).
   * @return group token, or {@code null} when the content line has no group
   */
  public String getGroup() {
    return group;
  }

  /**
   * Sets the optional group prefix.
   * @param group group token, or {@code null} to omit grouping
   */
  public void setGroup(String group) {
    this.group = group;
  }

  /**
   * Property name as stored (RFC 6350 Section 3.3).
   * @return property name; may be {@code null}
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the property name. Case is preserved; lookups are case-insensitive.
   * @param name IANA, {@code x-}, or other token; may be {@code null}
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Parameters in appearance order (RFC 6350 Section 5).
   * <p>
   * Never {@code null}. Allocates an empty {@code ArrayList} if the field is
   * unset. The returned list is live.
   * @return parameter list; never {@code null}
   */
  public List<VCardParameter> getParameters() {
    if (parameters == null) {
      parameters = new ArrayList<>();
    }
    return parameters;
  }

  /**
   * Replaces the parameter list.
   * @param parameters new list in appearance order; {@code null} is stored, and
   *                   {@link #getParameters()} then allocates an empty
   *                   {@code ArrayList}
   */
  public void setParameters(List<VCardParameter> parameters) {
    this.parameters = parameters;
  }

  /**
   * VALUE type token (RFC 6350 Section 5.2).
   * @return type such as {@link VCardValueType#TEXT}, or {@code null} if unset
   */
  public String getValueType() {
    return valueType;
  }

  /**
   * Sets the VALUE type token. Unknown tokens are kept so they survive
   * round-trip.
   * @param valueType RFC 6350 Section 4 token or extension; may be {@code null}
   */
  public void setValueType(String valueType) {
    this.valueType = valueType;
  }

  /**
   * Unstructured (typically TEXT) values, comma-separated on the wire
   * (RFC 6350 Section 4.1).
   * <p>
   * Never {@code null}. Allocates an empty {@code ArrayList} if the field is
   * unset. The returned list is live.
   * @return text values; never {@code null}
   */
  public List<String> getTextValues() {
    if (textValues == null) {
      textValues = new ArrayList<>();
    }
    return textValues;
  }

  /**
   * Replaces the unstructured value list.
   * @param textValues decoded values in comma-list order; {@code null} is
   *                   stored, and {@link #getTextValues()} then allocates an
   *                   empty {@code ArrayList}
   */
  public void setTextValues(List<String> textValues) {
    this.textValues = textValues;
  }

  /**
   * Structured compound value: outer list is {@code ';'} components, inner is
   * {@code ','} values (RFC 6350 Section 3.4; RFC 9554 Sections 2.1 and 2.2).
   * <p>
   * Never {@code null}. Allocates an empty {@code ArrayList} if the field is
   * unset. The returned list is live.
   * @return component lists; never {@code null}
   */
  public List<List<String>> getStructuredValues() {
    if (structuredValues == null) {
      structuredValues = new ArrayList<>();
    }
    return structuredValues;
  }

  /**
   * Replaces the structured component lists.
   * @param structuredValues outer {@code ';'} / inner {@code ','}; {@code null}
   *                         is stored, and {@link #getStructuredValues()} then
   *                         allocates an empty {@code ArrayList}
   */
  public void setStructuredValues(List<List<String>> structuredValues) {
    this.structuredValues = structuredValues;
  }

  /**
   * Complete TIMESTAMP (RFC 6350 Section 4.3.5) as {@link Instant}.
   * @return instant, or {@code null} when the value is not a complete timestamp
   */
  public Instant getTimestampValue() {
    return timestampValue;
  }

  /**
   * Sets the complete TIMESTAMP slot. Clears nothing else; writers prefer this
   * over TEXT when non-{@code null}.
   * @param timestampValue complete timestamp, or {@code null} to omit
   */
  public void setTimestampValue(Instant timestampValue) {
    this.timestampValue = timestampValue;
  }

  /**
   * Complete DATE (RFC 6350 Section 4.3.1) as {@link LocalDate}.
   * @return date, or {@code null} when the value is truncated or not a date
   */
  public LocalDate getDateValue() {
    return dateValue;
  }

  /**
   * Sets the complete DATE slot.
   * @param dateValue complete calendar date, or {@code null} to omit
   */
  public void setDateValue(LocalDate dateValue) {
    this.dateValue = dateValue;
  }

  /**
   * Incomplete DATE-AND-OR-TIME (RFC 6350 Section 4.3.4).
   * @return structured partial date/time, or {@code null} when complete or unused
   */
  public DateAndOrTime getDateAndOrTime() {
    return dateAndOrTime;
  }

  /**
   * Sets the incomplete DATE-AND-OR-TIME slot.
   * @param dateAndOrTime truncated or reduced value, or {@code null} to omit
   */
  public void setDateAndOrTime(DateAndOrTime dateAndOrTime) {
    this.dateAndOrTime = dateAndOrTime;
  }
  //</editor-fold>

  /**
   * {@inheritDoc}
   * <p>
   * Equality includes group, name, parameters, VALUE type, and all value slots.
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    VCardProperty other = (VCardProperty) obj;
    return Objects.equals(group, other.group)
        && Objects.equals(name, other.name)
        && Objects.equals(parameters, other.parameters)
        && Objects.equals(valueType, other.valueType)
        && Objects.equals(textValues, other.textValues)
        && Objects.equals(structuredValues, other.structuredValues)
        && Objects.equals(timestampValue, other.timestampValue)
        && Objects.equals(dateValue, other.dateValue)
        && Objects.equals(dateAndOrTime, other.dateAndOrTime);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public int hashCode() {
    return Objects.hash(group, name, parameters, valueType, textValues, structuredValues,
        timestampValue, dateValue, dateAndOrTime);
  }
}
