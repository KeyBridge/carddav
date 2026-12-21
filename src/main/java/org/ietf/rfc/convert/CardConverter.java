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
 * Converts between the in-memory JSContact {@link Card} (RFC 9553) and the
 * vCard {@link VCard} AST (RFC 6350, with RFC 9554 additions) using the mapping
 * in RFC 9555.
 * <p>
 * This interface exists so callers have a stable, RFC-named conversion surface
 * ({@link #toJsContact(VCard)} and {@link #toVCard(Card)}) without depending on
 * a particular implementation class. The two contact models are parallel ASTs;
 * they do not share fields. Conversion is specified, not invented: RFC 9555
 * Section 2 is vCard→JSContact, Section 3 is JSContact→vCard, and Appendix A
 * indexes the property map. jCard (RFC 7095) is JSON over the vCard AST and
 * therefore rides this converter (RFC 9555 §1.1) rather than a third model.
 * <p>
 * Expected implementation: apply RFC 9555 in both directions on in-memory ASTs
 * only (no text or JSON codecs). Follow §2, §3, and Appendix A; do not invent a
 * private mapping. A vCard without UID MUST receive a generated Card
 * {@code uid} that is the same for the same vCard (RFC 9555 §2.1.1); do not use
 * {@code UUID.randomUUID()}. When PROP-ID is present, use it as the JSContact
 * Id (RFC 9555 §2.1.2, §2.3.18); on the reverse path, every multi-valued
 * property MUST set PROP-ID to the map key (RFC 9555 §3.1). FN comes from
 * {@code name.full}, else a derived value with DERIVED=TRUE, else the empty
 * value (RFC 9555 §3.1). TIMESTAMP values become {@link java.time.Instant} and
 * LANGUAGE-TAG / Card {@code language} become {@link java.util.Locale} at this
 * boundary. Unknown or unmapped elements MUST survive the RFC escape hatches
 * and MUST NOT be dropped (stricter than the RFC MAY): {@code vCardProps}
 * (§2.15.1), {@code vCardParams} (§2.15.2), {@code vCardName} (§2.15.3), and
 * reverse JSPROP (§3.2.1), JSCOMPS (§3.3.1), and JSPTR (§3.3.2). TIME,
 * DATE-TIME, DATE-AND-OR-TIME, and month-or-day-only DATE go to those hatches
 * (RFC 9555 §2.2.2), not a fake datetime.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public interface CardConverter {

  /**
   * Convert a vCard AST to a JSContact Card (RFC 9555 Section 2).
   * <p>
   * Applies the general rules in §2.1 (uid in §2.1.1, choosing identifiers in
   * §2.1.2) and the per-property mappings in §§2.4–2.15. Unmapped properties
   * become {@code vCardProps} entries (RFC 9555 §2.15.1), not omissions.
   *
   * @param vCard source AST; {@code null} yields an empty Card whose uid is
   *              generated from a stable empty seed, never a random UUID
   * @return a Card; never {@code null}. {@code uid} is always set.
   */
  Card toJsContact(VCard vCard);

  /**
   * Convert a JSContact Card to a vCard AST (RFC 9555 Section 3).
   * <p>
   * Applies the reverse of Section 2 plus the extra rules in §3.1: PROP-ID on
   * each multi-valued property, FN derivation, and unknown-property handling
   * via JSPROP/JSPTR (§3.2.1, §3.3.2) and JSCOMPS (§3.3.1). {@code vCardProps}
   * entries convert back to vCard properties.
   *
   * @param card source Card; {@code null} yields an empty {@link VCard} with no
   *             properties
   * @return a VCard AST; never {@code null}
   */
  VCard toVCard(Card card);
}
