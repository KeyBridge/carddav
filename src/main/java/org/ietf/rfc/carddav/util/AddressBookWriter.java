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
package org.ietf.rfc.carddav.util;

import org.ietf.rfc.carddav.AddressBook;

/**
 * Writes an {@link AddressBook} as JSON wrapping nested vCard text bodies.
 * <p>
 * Not CardDAV HTTP and not a REPORT (RFC 6352 §8).
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressBookWriter {

  /**
   * Serialize an AddressBook as JSON.
   *
   * @param book collection to write
   * @return JSON text
   */
  public String write(AddressBook book) {
    return CardDavJsonb.jsonb().toJson(book);
  }
}
