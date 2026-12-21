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

import java.io.OutputStream;
import java.io.Writer;
import org.ietf.rfc.jscontact.Card;

/**
 * Writes an RFC 9553 Card as JSON.
 * <p>
 * This is the public writer for the JSContact media type {@code application/jscontact+json}
 * (RFC 9553 Section 3.1). Callers pass an in-memory {@link Card} and receive JSON text, or
 * write that document to a character or byte stream. Unset Card fields are omitted. The
 * optional media-type {@code version} parameter (Section 3.1) is not emitted as a header;
 * Card {@code version} is a JSON property.
 * <p>
 * Stateless. Instances may be reused. This type does not close the streams or writers it is
 * given.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class CardWriter {

  /**
   * Encodes a Card as JSON text suitable for {@code application/jscontact+json}.
   * @param card Card to encode; required, not {@code null}
   * @return Card JSON document; never {@code null} on success
   */
  public String write(Card card) {
    return JsContactJsonb.jsonb().toJson(card);
  }

  /**
   * Encodes a Card as JSON and writes it to {@code writer}. The caller owns {@code writer}
   * and must close it.
   * @param card Card to encode; required, not {@code null}
   * @param writer destination for Card JSON text; required, not {@code null}
   */
  public void write(Card card, Writer writer) {
    JsContactJsonb.jsonb().toJson(card, writer);
  }

  /**
   * Encodes a Card as JSON and writes UTF-8 bytes to {@code out}. The caller owns {@code out}
   * and must close it.
   * @param card Card to encode; required, not {@code null}
   * @param out destination for Card JSON bytes; required, not {@code null}
   */
  public void write(Card card, OutputStream out) {
    JsContactJsonb.jsonb().toJson(card, out);
  }
}
