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
 * Complete UTC timestamp used as {@link Anniversary#getDate()} (RFC 9553
 * Section 2.8.1).
 * <p>
 * {@code @type} MUST be {@code "Timestamp"} if set. RFC 9553 Section 1.3.4
 * requires {@code @type} on a Timestamp when it appears in a
 * {@code PartialDate|Timestamp} union (defaultType {@code PartialDate}).
 * {@code utc} is mandatory on the wire (RFC 9553 Section 1.4.5 UTCDateTime).
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Timestamp extends AbstractJsContactObject {

  /**
   * Point in time in UTC (RFC 9553 Section 2.8.1). Mandatory on the wire.
   * RFC 9553 Section 1.4.5 UTCDateTime stored as {@link Instant}; JSON-B uses
   * {@code JsonbUtcDateTimeAdapter} (RFC 3339, uppercase, offset {@code Z},
   * no trailing-zero fraction).
   */
  @JsonbTypeAdapter(JsonbUtcDateTimeAdapter.class)
  private Instant utc;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Timestamp"}.
   */
  public Timestamp() {
    super("Timestamp");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the UTC instant (RFC 9553 Section 2.8.1).
   *
   * @return UTCDateTime as {@link Instant}; {@code null} if not yet set
   *         (invalid on the wire)
   */
  public Instant getUtc() {
    return utc;
  }

  /**
   * Replaces the UTC instant (RFC 9553 Section 2.8.1).
   *
   * @param utc UTCDateTime; {@code null} clears the field (invalid on the
   *            wire)
   */
  public void setUtc(Instant utc) {
    this.utc = utc;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code utc}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and {@code utc} are equal
   */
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

  /**
   * {@inheritDoc} Mixes in {@code utc}.
   *
   * @return hash of superclass plus {@code utc}
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), utc);
  }
}
