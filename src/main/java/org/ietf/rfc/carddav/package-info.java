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
 * Thin CardDAV collection and address-object types: the RFC 6352 logical
 * model, not the protocol.
 * <p>
 * RFC 6352 Section 4 models an address book as a collection whose direct
 * children are address object resources. This package captures that
 * structure as {@link org.ietf.rfc.carddav.AddressBook} (Section 5.2) and
 * {@link org.ietf.rfc.carddav.AddressObject} (Section 5.1). It does not
 * implement OPTIONS, REPORT, MKCOL, filters, WebDAV properties, or HTTP.
 * A later CardDAV server can sit on these types.
 * <p>
 * RFC 6352 uses vCard as the default address-object body. In this library the
 * canonical contact is JSContact {@link org.ietf.rfc.jscontact.Card} (RFC
 * 9553). Each {@code AddressObject} therefore holds a {@code Card}, not a
 * vCard text body. Conversion to vCard or jCard is RFC 9555 plus the codecs
 * in {@code org.ietf.rfc.convert} and {@code org.ietf.rfc.jcard}.
 * <p>
 * {@link org.ietf.rfc.carddav.AddressObject#getHref()} is the CardDAV
 * resource identifier (the collection-child URL, RFC 6352 §5.2 / §6.3.2).
 * {@link org.ietf.rfc.jscontact.Card#getUid()} is the JSContact identity
 * (RFC 9553 §2.1.9). They are not the same field. RFC 6352 §5.1 requires
 * vCard UID unique within a collection; {@link org.ietf.rfc.carddav.AddressBook}
 * exposes that as a CRM helper ({@code findByUid}, {@code duplicateUids}),
 * not as protocol identity.
 * <p>
 * {@link org.ietf.rfc.carddav.util.AddressBookReader} and
 * {@link org.ietf.rfc.carddav.util.AddressBookWriter} are JSON-B I/O of this
 * collection type wrapping nested Cards. They are not HTTP and not a CardDAV
 * XML REPORT.
 *
 * @see org.ietf.rfc.carddav.AddressBook
 * @see org.ietf.rfc.carddav.AddressObject
 * @see org.ietf.rfc.jscontact.Card
 */
package org.ietf.rfc.carddav;
