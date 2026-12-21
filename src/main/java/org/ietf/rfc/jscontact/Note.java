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
 * Free-text note associated with the Card (RFC 9553 Section 2.8.3).
 * <p>
 * {@code @type} MUST be {@code "Note"} if set. {@code note} is mandatory on
 * the wire. {@code created} is RFC 9553 Section 1.4.5 UTCDateTime stored as
 * {@link Instant}. {@code author} is {@link Author}. Stored on
 * {@link Card#getNotes()} as {@code Id[Note]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Note extends AbstractJsContactObject {

  /**
   * Free-text value of this note (RFC 9553 Section 2.8.3). Mandatory on the
   * wire.
   */
  private String note;
  /**
   * Date and time when this note was created (RFC 9553 Section 2.8.3).
   * Optional. RFC 9553 Section 1.4.5 UTCDateTime stored as {@link Instant}.
   */
  @JsonbTypeAdapter(JsonbUtcDateTimeAdapter.class)
  private Instant created;
  /**
   * Author of this note (RFC 9553 Section 2.8.3). Optional.
   */
  private Author author;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Note"}.
   */
  public Note() {
    super("Note");
  }

  /**
   * True when {@code author} is non-null. Does not allocate.
   *
   * @return true when an author is present
   */
  public boolean hasAuthor() {
    return author != null;
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the free-text note (RFC 9553 Section 2.8.3).
   *
   * @return note body; {@code null} if not yet set (invalid on the wire)
   */
  public String getNote() {
    return note;
  }

  /**
   * Replaces the free-text note (RFC 9553 Section 2.8.3).
   *
   * @param note note body; {@code null} clears the field (invalid on the wire)
   */
  public void setNote(String note) {
    this.note = note;
  }
  /**
   * Returns the note creation time (RFC 9553 Section 2.8.3).
   *
   * @return UTCDateTime as {@link Instant}; {@code null} if unset
   */
  public Instant getCreated() {
    return created;
  }

  /**
   * Replaces the note creation time (RFC 9553 Section 2.8.3).
   *
   * @param created UTCDateTime; {@code null} clears the field
   */
  public void setCreated(Instant created) {
    this.created = created;
  }
  /**
   * Returns the note author (RFC 9553 Section 2.8.3).
   *
   * @return author; {@code null} if unset
   */
  public Author getAuthor() {
    return author;
  }

  /**
   * Replaces the note author (RFC 9553 Section 2.8.3).
   *
   * @param author note author; {@code null} clears the field
   */
  public void setAuthor(Author author) {
    this.author = author;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares {@code note}, {@code created}, and
   * {@code author}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and the three note fields are
   *         equal
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    Note other = (Note) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(note, other.note)
        && Objects.equals(created, other.created)
        && Objects.equals(author, other.author);
  }

  /**
   * {@inheritDoc} Mixes in {@code note}, {@code created}, and {@code author}.
   *
   * @return hash of superclass plus the three note fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), note, created, author);
  }
}
