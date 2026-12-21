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
 * One vCard content line as a typed property.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardProperty {

  private String group;
  private String name;
  private List<VCardParameter> parameters = new ArrayList<>();
  private String valueType;
  private List<String> textValues = new ArrayList<>();
  /**
   * Structured N/ADR: outer list is ';'-separated components; inner is ','-separated.
   */
  private List<List<String>> structuredValues;
  private Instant timestampValue;
  private LocalDate dateValue;
  private DateAndOrTime dateAndOrTime;

  public VCardProperty() {
  }

  public VCardProperty(String name, String value) {
    this.name = name;
    this.valueType = VCardValueType.defaultFor(name);
    this.textValues.add(value);
  }

  public static VCardProperty text(String name, String value) {
    VCardProperty p = new VCardProperty();
    p.name = name;
    p.valueType = VCardValueType.TEXT;
    p.textValues.add(value);
    return p;
  }

  public void addParameter(VCardParameter parameter) {
    getParameters().add(parameter);
  }

  public void addParameter(String name, String value) {
    getParameters().add(new VCardParameter(name, value));
  }

  public String parameter(String name) {
    if (parameters == null || name == null) {
      return null;
    }
    for (VCardParameter p : parameters) {
      if (p.getName() != null && p.getName().equalsIgnoreCase(name)) {
        return p.firstValue();
      }
    }
    return null;
  }

  public String textValue() {
    return textValues == null || textValues.isEmpty() ? null : textValues.get(0);
  }

  public String nameUpper() {
    return name == null ? null : name.toUpperCase(Locale.ROOT);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getGroup() {
    return group;
  }

  public void setGroup(String group) {
    this.group = group;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<VCardParameter> getParameters() {
    if (parameters == null) {
      parameters = new ArrayList<>();
    }
    return parameters;
  }

  public void setParameters(List<VCardParameter> parameters) {
    this.parameters = parameters;
  }

  public String getValueType() {
    return valueType;
  }

  public void setValueType(String valueType) {
    this.valueType = valueType;
  }

  public List<String> getTextValues() {
    if (textValues == null) {
      textValues = new ArrayList<>();
    }
    return textValues;
  }

  public void setTextValues(List<String> textValues) {
    this.textValues = textValues;
  }

  public List<List<String>> getStructuredValues() {
    if (structuredValues == null) {
      structuredValues = new ArrayList<>();
    }
    return structuredValues;
  }

  public void setStructuredValues(List<List<String>> structuredValues) {
    this.structuredValues = structuredValues;
  }

  public Instant getTimestampValue() {
    return timestampValue;
  }

  public void setTimestampValue(Instant timestampValue) {
    this.timestampValue = timestampValue;
  }

  public LocalDate getDateValue() {
    return dateValue;
  }

  public void setDateValue(LocalDate dateValue) {
    this.dateValue = dateValue;
  }

  public DateAndOrTime getDateAndOrTime() {
    return dateAndOrTime;
  }

  public void setDateAndOrTime(DateAndOrTime dateAndOrTime) {
    this.dateAndOrTime = dateAndOrTime;
  }
  //</editor-fold>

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

  @Override
  public int hashCode() {
    return Objects.hash(group, name, parameters, valueType, textValues, structuredValues,
        timestampValue, dateValue, dateAndOrTime);
  }
}
