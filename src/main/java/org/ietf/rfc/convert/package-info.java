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
 * RFC 9555 conversion between the in-memory JSContact {@link org.ietf.rfc.jscontact.Card}
 * and the vCard {@link org.ietf.rfc.vcard.VCard} AST.
 * <p>
 * This package is the mapping specified in RFC 9555, not an ad-hoc field copy.
 * Section 2 converts vCard to JSContact; Section 3 converts JSContact to vCard
 * by applying the reverse of those rules plus the extra constraints in §3.1
 * (PROP-ID on every multi-valued property, FN derivation, unknown-property
 * handling). Appendix A of RFC 9555 is the property-by-property index.
 * <p>
 * Both directions operate on in-memory ASTs. Callers pass a {@code VCard} or a
 * {@code Card}; they do not pass vCard text or JSContact JSON. jCard (RFC 7095)
 * rides the same vCard AST: convert with {@link org.ietf.rfc.convert.CardConverter},
 * then read or write JSON with {@link org.ietf.rfc.jcard.util.JCardReader} and
 * {@link org.ietf.rfc.jcard.util.JCardWriter} (RFC 9555 §1.1). This package does
 * not own a third contact model.
 * <p>
 * Unknown or unmapped elements MUST survive the RFC escape hatches; they are
 * not dropped (stricter than the RFC MAY in §2.15 and §3.1.1):
 * <ul>
 *   <li>JSContact {@code vCardProps} (RFC 9555 §2.15.1) holds jCard-encoded
 *       vCard properties that have no IANA-registered JSContact counterpart.</li>
 *   <li>JSContact {@code vCardParams} (RFC 9555 §2.15.2) holds parameters of a
 *       converted vCard property that do not map to a registered JSContact
 *       member.</li>
 *   <li>JSContact {@code vCardName} (RFC 9555 §2.15.3) preserves the vCard
 *       property name when several vCard properties convert to the same
 *       JSContact type (for example IMPP and SOCIALPROFILE both become
 *       {@code OnlineService}).</li>
 *   <li>Reverse conversion uses JSPROP (RFC 9555 §3.2.1) and JSPTR (RFC 9555
 *       §3.3.2) for JSContact members that have no IANA-registered vCard
 *       property, and JSCOMPS (RFC 9555 §3.3.1) for ordered name and address
 *       components.</li>
 * </ul>
 * TIME, DATE-TIME, DATE-AND-OR-TIME, and month-or-day-only DATE values do not
 * convert to a JSContact datetime type; they go through the hatches (RFC 9555
 * §2.2.2).
 * <p>
 * {@link org.ietf.rfc.convert.CardConverter} is the API.
 * {@link org.ietf.rfc.convert.Rfc9555CardConverter} is the RFC 9555
 * implementation, with methods grouped by the RFC 9555 section they implement.
 *
 * @see org.ietf.rfc.convert.CardConverter
 * @see org.ietf.rfc.convert.Rfc9555CardConverter
 * @see org.ietf.rfc.jscontact.Card
 * @see org.ietf.rfc.vcard.VCard
 */
package org.ietf.rfc.convert;
