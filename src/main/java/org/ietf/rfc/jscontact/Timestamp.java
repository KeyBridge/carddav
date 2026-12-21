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

import java.time.Instant;
import java.util.Objects;
import jakarta.json.bind.annotation.JsonbTypeAdapter;
import org.ietf.rfc.jscontact.util.JsonbUtcDateTimeAdapter;


/**
 * RFC 9553 Timestamp.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Timestamp extends AbstractJsContactObject {

  @JsonbTypeAdapter(JsonbUtcDateTimeAdapter.class)
  private Instant utc;

  public Timestamp() {
    super("Timestamp");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public Instant getUtc() {
    return utc;
  }

  public void setUtc(Instant utc) {
    this.utc = utc;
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
    Timestamp other = (Timestamp) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(utc, other.utc);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), utc);
  }
}
