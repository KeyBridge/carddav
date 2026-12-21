# lib-carddav

In-memory contact and address-book types for JSContact (RFC 9553) and a thin CardDAV resource model (RFC 6352). Lives at `~/Workspace/lib/oss/lib-carddav`.

## Requirements

## JSContact is the canonical contact

We do this because the CRM will use these types immediately, a JPA mapping will come later, and a CardDAV server (our own analogue of iCloud / Active Directory contacts) will come after that. JSContact is the primary use vector. vCard and jCard stay for backwards compatibility with other formats.

Therefore: all CRM, persistence, and CardDAV-server work depends on the JSContact `Card` types. vCard lives in its own package as a parallel AST. Conversion between those in-memory models is RFC 9555 (this library, this pass), not ad-hoc field copies. xCard codecs are held.

Applies to: this library.
Learned: 2026-12-21.

## This library is in-memory only

We do this because persistence, SQL, and tenant logic belong in a later JPA library, and CardDAV HTTP/WebDAV belongs in a later server.

Therefore: no JPA, database, JSONB columns, repositories, or protocol handlers here. Types, readers/writers, and RFC 9555 conversion between in-memory models only.

Applies to: this library.
Learned: 2026-12-21.

## RFC maps stay on the wire; helpers stay off it

We do this because RFC 9553 stores multi-valued properties as Id-keyed maps, and JSON-B must round-trip that shape. Programmatic access still needs list-style and primary-value helpers. Developers also want add-one-entry methods, not only collection setters.

Therefore: store `Map<String, T>` as the RFC does. Getters/setters remain the JSON-B surface (`@JsonbTransient` on helpers). Add methods live outside the Accessors fold: `addEmail`, `putEmail(id, …)`, `removeEmail`, value iterators, `primaryEmail`, and the same pattern on other maps and on the vCard property list. Map and list getters return empty mutable collections, never null.

Applies to: JSContact and vCard types.
Learned: 2026-12-21.

## java.time and Locale on the types; converters on the wire

We do this because String timestamps and language tags are hostile to callers, and JSON/text still need a single RFC representation.

Therefore: `UTCDateTime` fields are `Instant` with a converter that emits RFC 9553 (RFC 3339, uppercase, offset `Z`, no trailing-zero fraction). Language tags are `Locale` with BCP-47 converters. Incomplete dates (`PartialDate`, vCard DATE-AND-OR-TIME) stay structured types, not `String` and not a fake `LocalDate`. Do not depend on `lib-jsonb-adapter` (it swallows parse errors). Adapters live in this module.

Applies to: JSContact and vCard types, JSON-B and text codecs.
Learned: 2026-12-21.

## Readers and writers are the I/O surface

We do this because callers will read and write top-level objects, not poke codec internals. Those utilities, plus the friendly accessors, are what we test.

Therefore: each top-level object has a reader and a writer: JSContact `Card` (JSON), vCard (RFC 6350 text), jCard (RFC 7095 JSON over the vCard AST), and the CardDAV `AddressBook` (JSON wrapping Cards). Round-trip tests (object → write → read → accessors) are required. A lorem-ipsum entity builder in `src/test` feeds those tests. xCard remains held.

Applies to: `util` readers/writers and `src/test`.
Learned: 2026-12-21.

## RFC 9555 conversion is a first-class utility

We do this because callers will move data between JSContact and vCard/jCard, and the mapping is already specified. Withholding it left the two models disconnected.

Therefore: `CardConverter` implements RFC 9555 in both directions on the in-memory ASTs (`VCard` ↔ `Card`). jCard rides the vCard AST (converter + jCard reader/writer). Unknown/unmapped elements use the RFC escape hatches (`vCardProps`, `vCardParams`, `vCardName`, and the reverse `JSPROP` / `JSCOMPS` / `JSPTR`). Tests cover RFC 9555 examples and lorem convert-round-trips. Do not invent a private mapping.

Applies to: `org.ietf.rfc.convert`.
Learned: 2026-12-21.

## Thin CardDAV wrapper, not the protocol

We do this because a later CardDAV server will need collection and address-object resources, but this pass is the logical model only.

Therefore: model `AddressBook` (collection) and `AddressObject` (href, etag, card). Do not implement OPTIONS, REPORT, MKCOL, filters, or WebDAV properties this pass. `AddressObject.href` is the CardDAV resource id (RFC 6352). `Card.uid` is the JSContact identity. Uid uniqueness inside a collection is a CRM helper, not the protocol identity.

Applies to: `org.ietf.rfc.carddav`.
Learned: 2026-12-21.

## Address object body is JSContact Card

We do this because RFC 6352 polymorphism is media-type conversion at the HTTP edge (vCard 3 vs 4, advertised formats), not a second in-memory contact model. JSContact is the canonical contact; vCard and jCard are interchange.

Therefore: `AddressObject.card` is `org.ietf.rfc.jscontact.Card`. Do not introduce `AbstractCard` or a contact-body interface. A later CardDAV server converts that Card to the requested media type with the existing codecs. Raw octets plus a media type may sit beside the Card later; they do not replace it.

Applies to: `org.ietf.rfc.carddav.AddressObject`.
Learned: 2026-12-21.
