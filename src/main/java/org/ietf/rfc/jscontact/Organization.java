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
 * RFC 9553 Organization.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Organization extends AbstractJsContactObject {

  private String name;
  private List<OrgUnit> units;
  private String sortAs;
  private Map<String, Boolean> contexts;

  public Organization() {
    super("Organization");
  }


  public void addUnit(OrgUnit unit) {
    getUnits().add(unit);
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
  public List<OrgUnit> getUnits() {
    if (units == null) {
      units = new ArrayList<>();
    }
    return units;
  }

  public void setUnits(List<OrgUnit> units) {
    this.units = units;
  }
  public String getSortAs() {
    return sortAs;
  }

  public void setSortAs(String sortAs) {
    this.sortAs = sortAs;
  }
  public Map<String, Boolean> getContexts() {
    if (contexts == null) {
      contexts = new LinkedHashMap<>();
    }
    return contexts;
  }

  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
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
    Organization other = (Organization) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(name, other.name)
        && Objects.equals(units, other.units)
        && Objects.equals(sortAs, other.sortAs)
        && Objects.equals(contexts, other.contexts);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), name, units, sortAs, contexts);
  }
}
