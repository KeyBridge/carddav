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
 * RFC 9553 Title.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Title extends AbstractJsContactObject {

  private String name;
  private String kind;
  private String organizationId;

  public Title() {
    super("Title");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
  public String getKind() {
    return kind;
  }

  public void setKind(String kind) {
    this.kind = kind;
  }
  public String getOrganizationId() {
    return organizationId;
  }

  public void setOrganizationId(String organizationId) {
    this.organizationId = organizationId;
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
    Title other = (Title) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(name, other.name)
        && Objects.equals(kind, other.kind)
        && Objects.equals(organizationId, other.organizationId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), name, kind, organizationId);
  }
}
