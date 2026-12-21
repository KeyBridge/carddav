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
import org.ietf.rfc.jscontact.util.JsContactJsonb;

/**
 * Writes an {@link AddressBook} as JSON wrapping nested JSContact Cards.
 * <p>
 * This is JSON-B I/O of the in-memory collection type, not CardDAV HTTP and
 * not a CARDDAV:addressbook-query / addressbook-multiget XML REPORT (RFC 6352
 * §8). Nested Cards use {@link JsContactJsonb}. The document shape is the
 * {@link AddressBook} bean (href, description, addressObjects with href, etag,
 * and card), not a bare Card array.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressBookWriter {

  /**
   * Serialize an AddressBook, including nested Cards, as JSON.
   *
   * @param book collection to write; {@code null} is encoded as JSON null by
   *             the provider
   * @return JSON text; never {@code null} on a non-null book
   */
  public String write(AddressBook book) {
    return JsContactJsonb.jsonb().toJson(book);
  }
}
