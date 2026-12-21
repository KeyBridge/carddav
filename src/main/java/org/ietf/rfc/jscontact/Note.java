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
 * RFC 9553 Note.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Note extends AbstractJsContactObject {

  private String note;
  @JsonbTypeAdapter(JsonbUtcDateTimeAdapter.class)
  private Instant created;
  private Author author;

  public Note() {
    super("Note");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }
  public Instant getCreated() {
    return created;
  }

  public void setCreated(Instant created) {
    this.created = created;
  }
  public Author getAuthor() {
    return author;
  }

  public void setAuthor(Author author) {
    this.author = author;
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
    Note other = (Note) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(note, other.note)
        && Objects.equals(created, other.created)
        && Objects.equals(author, other.author);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), note, created, author);
  }
}
