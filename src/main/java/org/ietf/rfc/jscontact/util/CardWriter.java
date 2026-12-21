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
 * Write a JSContact Card as JSON.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class CardWriter {

  public String write(Card card) {
    return JsContactJsonb.jsonb().toJson(card);
  }

  public void write(Card card, Writer writer) {
    JsContactJsonb.jsonb().toJson(card, writer);
  }

  public void write(Card card, OutputStream out) {
    JsContactJsonb.jsonb().toJson(card, out);
  }
}
