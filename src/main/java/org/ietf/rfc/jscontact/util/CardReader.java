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
package org.ietf.rfc.jscontact.util;

import java.io.InputStream;
import java.io.Reader;
import org.ietf.rfc.jscontact.Card;

/**
 * Reads an RFC 9553 Card from JSON.
 * <p>
 * This is the public reader for the JSContact media type {@code application/jscontact+json}
 * (RFC 9553 Section 3.1). Callers pass a complete Card document as a String, character stream,
 * or byte stream and receive an in-memory {@link Card}. The optional media-type {@code version}
 * parameter (Section 3.1) is not interpreted here; Card {@code version} is taken from the JSON
 * object.
 * <p>
 * Stateless. Instances may be reused. This type does not close the streams or readers it is
 * given.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class CardReader {

  /**
   * Parses a Card from JSON text.
   * @param json complete Card JSON document; required, not {@code null}
   * @return parsed {@link Card}; never {@code null} on success
   */
  public Card read(String json) {
    return JsContactJsonb.jsonb().fromJson(json, Card.class);
  }

  /**
   * Parses a Card from a character stream positioned at the start of a Card JSON document.
   * The caller owns {@code reader} and must close it.
   * @param reader character source of Card JSON; required, not {@code null}
   * @return parsed {@link Card}; never {@code null} on success
   */
  public Card read(Reader reader) {
    return JsContactJsonb.jsonb().fromJson(reader, Card.class);
  }

  /**
   * Parses a Card from a byte stream. Encoding follows {@code application/json} (RFC 8259),
   * typically UTF-8. The caller owns {@code in} and must close it.
   * @param in byte source of Card JSON; required, not {@code null}
   * @return parsed {@link Card}; never {@code null} on success
   */
  public Card read(InputStream in) {
    return JsContactJsonb.jsonb().fromJson(in, Card.class);
  }
}
