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
 * jCard (RFC 7095) JSON codecs over the vCard AST.
 * <p>
 * jCard is a JSON representation of vCard, not a third contact model. The
 * in-memory type is still {@link org.ietf.rfc.vcard.VCard}. This package
 * serializes that AST to the RFC 7095 array form and parses it back. JSContact
 * conversion is RFC 9555 in {@link org.ietf.rfc.convert}; jCard rides the
 * vCard AST (RFC 9555 §1.1).
 * <p>
 * RFC 7095 Section 3 converts vCard to jCard. A jCard object is an array of
 * two elements: the string {@code "vcard"} and an array of properties
 * (RFC 7095 §3.2). Each property is an array of at least four elements: the
 * lowercase name, a parameters object, the lowercase value-type identifier,
 * and one or more values (RFC 7095 §3.3). BEGIN and END MUST NOT appear as
 * properties (RFC 7095 §3.2); the outer {@code "vcard"} array is the entity.
 * <p>
 * Special cases:
 * <ul>
 *   <li>VERSION (RFC 7095 §3.3.1.1) is mandatory and MUST be the first
 *       property of the inner array. This library always writes
 *       {@code ["version", {}, "text", "4.0"]} and does not store VERSION on
 *       the AST.</li>
 *   <li>Grouping (RFC 7095 §3.3.1.2) is a {@code group} parameter on the
 *       property, never a dotted name prefix. The AST keeps group as
 *       {@link org.ietf.rfc.vcard.VCardProperty#getGroup()}.</li>
 *   <li>Structured values (RFC 7095 §3.3.1.3) are nested arrays; missing
 *       components are empty strings, and a component with multiple values is
 *       itself an array.</li>
 *   <li>Parameters (RFC 7095 §3.4) are a JSON object with lowercase names.
 *       VALUE is not a parameter; it is the third array element. Multi-valued
 *       parameters are JSON arrays (RFC 7095 §3.4.2).</li>
 * </ul>
 * RFC 7095 Section 4 is the reverse: jCard to vCard. Character escaping and
 * line folding belong to the vCard text codec, not these JSON codecs. Unknown
 * value types use {@code "unknown"} (RFC 7095 §5).
 *
 * @see org.ietf.rfc.jcard.util.JCardReader
 * @see org.ietf.rfc.jcard.util.JCardWriter
 * @see org.ietf.rfc.vcard.VCard
 */
package org.ietf.rfc.jcard;
