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
 * RFC 9553 Relation.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Relation extends AbstractJsContactObject {

  private Map<String, Boolean> relation;

  public Relation() {
    super("Relation");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public Map<String, Boolean> getRelation() {
    if (relation == null) {
      relation = new LinkedHashMap<>();
    }
    return relation;
  }

  public void setRelation(Map<String, Boolean> relation) {
    this.relation = relation;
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
    Relation other = (Relation) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(relation, other.relation);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), relation);
  }
}
