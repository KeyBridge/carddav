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

import jakarta.json.bind.annotation.JsonbTypeDeserializer;
import java.util.Objects;
import org.ietf.rfc.jscontact.util.AnniversaryDateDeserializer;




/**
 * RFC 9553 Anniversary. date is PartialDate or Timestamp.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Anniversary extends AbstractJsContactObject {

  private String kind;
  @JsonbTypeDeserializer(AnniversaryDateDeserializer.class)
  private AbstractJsContactObject date;
  private Address place;

  public Anniversary() {
    super("Anniversary");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getKind() {
    return kind;
  }

  public void setKind(String kind) {
    this.kind = kind;
  }
  public AbstractJsContactObject getDate() {
    return date;
  }

  public void setDate(AbstractJsContactObject date) {
    this.date = date;
  }
  public Address getPlace() {
    return place;
  }

  public void setPlace(Address place) {
    this.place = place;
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
    Anniversary other = (Anniversary) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(kind, other.kind)
        && Objects.equals(date, other.date)
        && Objects.equals(place, other.place);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), kind, date, place);
  }
}
