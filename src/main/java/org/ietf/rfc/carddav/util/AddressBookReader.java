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
 * Reads an {@link AddressBook} JSON document wrapping nested JSContact Cards.
 * <p>
 * This is JSON-B I/O of the in-memory collection type, not CardDAV HTTP, not
 * a REPORT, and not a bare Card array. Nested {@link org.ietf.rfc.jscontact.Card}
 * values use the same {@link JsContactJsonb} configuration as standalone
 * JSContact (UTCDateTime, Locale, JCardProp adapters). Href, etag, and
 * description are ordinary JSON fields on this library's types; they are not
 * WebDAV properties.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressBookReader {

  /**
   * Parse an AddressBook JSON document.
   * <p>
   * JSON-B parse failures propagate as runtime exceptions from the provider.
   *
   * @param json complete JSON document; never {@code null}
   * @return the collection; never {@code null} on success
   */
  public AddressBook read(String json) {
    return JsContactJsonb.jsonb().fromJson(json, AddressBook.class);
  }
}
