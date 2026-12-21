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
 * RFC 9553 PersonalInfo.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class PersonalInfo extends AbstractJsContactObject {

  private String kind;
  private String value;
  private String level;
  private Integer listAs;
  private String label;

  public PersonalInfo() {
    super("PersonalInfo");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getKind() {
    return kind;
  }

  public void setKind(String kind) {
    this.kind = kind;
  }
  public String getValue() {
    return value;
  }

  public void setValue(String value) {
    this.value = value;
  }
  public String getLevel() {
    return level;
  }

  public void setLevel(String level) {
    this.level = level;
  }
  public Integer getListAs() {
    return listAs;
  }

  public void setListAs(Integer listAs) {
    this.listAs = listAs;
  }
  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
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
    PersonalInfo other = (PersonalInfo) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(kind, other.kind)
        && Objects.equals(value, other.value)
        && Objects.equals(level, other.level)
        && Objects.equals(listAs, other.listAs)
        && Objects.equals(label, other.label);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), kind, value, level, listAs, label);
  }
}
