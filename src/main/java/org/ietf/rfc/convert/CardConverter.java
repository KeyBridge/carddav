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
package org.ietf.rfc.convert;

import org.ietf.rfc.jscontact.Card;
import org.ietf.rfc.vcard.VCard;

/**
 * RFC 9555 conversion between in-memory JSContact and vCard.
 * <p>
 * Unknown or unmapped elements use the RFC escape hatches ({@code vCardProps},
 * {@code vCardParams}, {@code vCardName}, and reverse {@code JSPROP} /
 * {@code JSCOMPS} / {@code JSPTR}). They are not dropped.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public interface CardConverter {

  /**
   * Convert a vCard AST to a JSContact Card (RFC 9555 §2).
   *
   * @param vCard source; null yields an empty Card with a generated uid
   * @return Card
   */
  Card toJsContact(VCard vCard);

  /**
   * Convert a JSContact Card to a vCard AST (RFC 9555 §3).
   *
   * @param card source
   * @return VCard
   */
  VCard toVCard(Card card);
}
