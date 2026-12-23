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
 * Each {@link org.ietf.rfc.carddav.AddressObject} holds a
 * {@link org.ietf.rfc.vcard.VCard} body (RFC 6352 §5.1). JSContact is
 * {@code lib-jscontact}. This package does not implement OPTIONS, REPORT,
 * MKCOL, filters, WebDAV properties, or HTTP.
 *
 * @see org.ietf.rfc.carddav.AddressBook
 * @see org.ietf.rfc.carddav.AddressObject
 * @see org.ietf.rfc.vcard.VCard
 */
package org.ietf.rfc.carddav;
