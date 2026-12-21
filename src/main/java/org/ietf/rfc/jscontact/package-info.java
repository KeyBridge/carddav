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
/**
 * In-memory JSContact type graph (RFC 9553) plus RFC 9555 conversion escape
 * hatches.
 * <p>
 * RFC 9553 defines an I-JSON contact-card model as an alternative to vCard.
 * {@link org.ietf.rfc.jscontact.Card} is the top-level object. Nested types in
 * this package ({@link org.ietf.rfc.jscontact.Name},
 * {@link org.ietf.rfc.jscontact.Address},
 * {@link org.ietf.rfc.jscontact.EmailAddress}, and the rest) form the graph.
 * A Card stores contact information of a person, organization, or company
 * (RFC 9553 Section 2).
 * <p>
 * Multi-valued RFC properties are {@code Map<String, T>} keyed by RFC 9553
 * Section 1.4.1 {@code Id} (1–255 octets, RFC 4648 base64url alphabet without
 * pad). Map getters allocate
 * an empty {@link java.util.LinkedHashMap} when the field is null and never
 * return null. List getters allocate an empty {@link java.util.ArrayList} when
 * the field is null and never return null. {@code add*}, {@code put*},
 * {@code remove*}, {@code primary*}, and value iterators on {@code Card} are
 * Java helpers, not wire fields.
 * <p>
 * RFC 9553 Section 1.4.5 {@code UTCDateTime} properties are
 * {@link java.time.Instant} (RFC 3339, uppercase, offset {@code Z}, no
 * trailing-zero fraction). Language tags (RFC 5646) are
 * {@link java.util.Locale}. {@code pref} is RFC 9553 Section 1.5.3
 * {@code UnsignedInt} in the range 1–100; lower is more preferred.
 * {@code @type} (RFC 9553 Section 1.3.4) is set in constructors to the
 * JSContact type name.
 * <p>
 * RFC 9555 defines conversion between JSContact and vCard. Unknown or unmapped
 * vCard material is kept on this graph as {@code vCardProps} (RFC 9555 Section
 * 2.15.1, {@link org.ietf.rfc.jscontact.Card} only), {@code vCardParams}
 * (Section 2.15.2), and {@code vCardName} (Section 2.15.3).
 * {@link org.ietf.rfc.jscontact.JCardProp} is the RFC 7095 jCard property
 * tuple used by {@code vCardProps}.
 *
 * @see <a href="https://www.rfc-editor.org/rfc/rfc9553.html">RFC 9553</a>
 * @see <a href="https://www.rfc-editor.org/rfc/rfc9555.html">RFC 9555</a>
 */
package org.ietf.rfc.jscontact;
