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
 * vCard 4 property-list AST (RFC 6350), including the RFC 9554 updates.
 * <p>
 * This package models a vCard as an ordered list of content lines
 * ({@link org.ietf.rfc.vcard.VCard} of {@link org.ietf.rfc.vcard.VCardProperty}),
 * not one Java type per RFC 6350 property. It is a parallel AST to JSContact
 * ({@code org.ietf.rfc.jscontact}). JSContact is the canonical contact in this
 * library; vCard remains for interchange. Conversion between the two in-memory
 * models is RFC 9555 ({@code org.ietf.rfc.convert}), not ad-hoc field copies.
 * <p>
 * RFC 6350 Section 3.3 defines a vCard entity as {@code BEGIN:VCARD},
 * {@code VERSION:4.0} immediately after BEGIN (Section 6.7.9), one or more
 * content lines, and {@code END:VCARD} (Sections 6.1.1 and 6.1.2).
 * {@link org.ietf.rfc.vcard.VCard} stores only the content-line property list;
 * readers drop BEGIN/END/VERSION and writers always emit them. Property names
 * and parameter names are case-insensitive (Section 3.3). The charset is UTF-8
 * with no override (Section 3.1). RFC 9554 extends ADR and N structured values
 * (Sections 2.1 and 2.2) and adds properties and parameters used with JSContact.
 * <p>
 * Parameters are {@link org.ietf.rfc.vcard.VCardParameter}: RFC 6350 Section 5
 * (LANGUAGE, VALUE, PREF, ALTID, PID, TYPE, MEDIATYPE, CALSCALE, SORT-AS, GEO,
 * TZ) plus RFC 9554 Section 4 (AUTHOR, AUTHOR-NAME, CREATED, DERIVED, LABEL,
 * PHONETIC, PROP-ID, SCRIPT, SERVICE-TYPE, USERNAME). Multi-valued parameters
 * use comma-separated values (RFC 6350 Section 5). Parameter encoding of
 * newline, caret, and DQUOTE is RFC 6868.
 * <p>
 * Value types are RFC 6350 Section 4 string tokens
 * ({@link org.ietf.rfc.vcard.type.VCardValueType}) so unknown tokens survive.
 * Complete TIMESTAMP values are {@link java.time.Instant}; complete DATE values
 * are {@link java.time.LocalDate}. Incomplete DATE-AND-OR-TIME (Section 4.3.4)
 * stays {@link org.ietf.rfc.vcard.DateAndOrTime}, not {@code String} and not a
 * fake {@code LocalDate}. Structured N and ADR values are lists of components
 * (RFC 6350 Section 3.4; RFC 9554 Sections 2.1 and 2.2).
 * <p>
 * Public text I/O is {@link org.ietf.rfc.vcard.util.VCardReader} and
 * {@link org.ietf.rfc.vcard.util.VCardWriter}.
 * {@link org.ietf.rfc.vcard.util.VCardLineCodec} implements RFC 6350
 * Section 3.2 line folding (75 octets, UTF-8 sequences kept contiguous),
 * Section 3.4 TEXT escaping, and RFC 6868 caret escapes. jCard (RFC 7095) is a
 * JSON serialization of this same AST, not a third object model. xCard
 * (RFC 6351) codecs are held this pass. vCard 2.1/3 quoted-printable is not
 * supported.
 */
package org.ietf.rfc.vcard;
