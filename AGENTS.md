# lib-carddav

How to **use** this library. Path: `~/Workspace/lib/oss/lib-carddav`. Do not reopen the RFCs for ordinary import, export, or CRM work. Why lives under [Requirements](#requirements) — open it only if a rule below forbids the approach you wanted, or if you are changing this module.

**Canonical type:** `org.ietf.rfc.jscontact.Card`. Everything else is interchange or a collection wrapper.

```text
.vcf / vCard text          jCard JSON
        \                     /
         -->  VCard AST  --CardConverter-->  Card  <-- JSContact JSON
              (property list)   RFC 9555     (Id maps)
```

## Task → call

| Task | Call |
|---|---|
| Create / mutate a contact | `Card.getInstance(uid)` then setters / `add*` |
| JSContact JSON in/out | `CardReader` / `CardWriter` |
| `.vcf` / vCard 4 text in/out | `VCardReader` / `VCardWriter` |
| jCard JSON in/out | `JCardReader` / `JCardWriter` (returns/takes `VCard`, not `Card`) |
| vCard/jCard ↔ JSContact | `Rfc9555CardConverter.getInstance()` — never copy fields |
| Address book of contacts | `AddressBook` + `AddressObject` (body is `Card`) |
| Display name | `card.displayName()` |

Maven: `org.ietf.rfc:carddav:1.0.0`. JDK 11. JSON-B/JSON-P APIs are `provided`. No `record`.

## Do

- Keep application state on `Card`. Convert at the edge.
- Use `addEmail` / `putEmail` / `removeEmail` / `emailValues` / `primaryEmail` (same pattern on phone, address, nickname, org, title, note, …).
- Leave `vCardProps`, `vCardParams`, `vCardName` on the object if you round-trip; they are unmapped vCard bits.
- Timestamps: `Instant`. Language: `Locale`. Incomplete dates: `PartialDate` / `DateAndOrTime`.
- Address-book identity: `AddressObject.href` is the resource id. `Card.uid` is the contact id. Use `findByHref` vs `findByUid` accordingly.

## Do not

- Do not field-copy `VCard` ↔ `Card`. Use `CardConverter`.
- Do not invent `AbstractCard` or a contact-body interface. `AddressObject.card` is `Card`.
- Do not give jCard its own contact type. It is JSON over the vCard AST.
- Do not implement CardDAV HTTP (OPTIONS, REPORT, MKCOL), xCard, or JPA here.
- Do not depend on `lib-jsonb-adapter`.
- Do not use `List.of()` for bean collections you will mutate. Map/list getters allocate empty mutable collections; they never return null. Use `hasEmails()` / `hasComponents()` (same pattern) to test presence without allocating.
- Do not strip unknown properties to “simplify” the model.

## Recipes

### JSContact

```java
Card card = Card.getInstance("urn:uuid:f81d4fae-7dec-11d0-a765-00a0c91e6bf6");
Name name = new Name();
name.setFull("Jane Doe");
card.setName(name);
EmailAddress email = new EmailAddress();
email.setAddress("jane@example.com");
card.addEmail(email);

String json = new CardWriter().write(card);
Card again = new CardReader().read(json);
```

`uid` + `version` are mandatory on the wire. `getInstance` sets both (`version` = `"1.0"`).

### vCard 4 text

```java
VCard vcard = new VCardReader().read(vcfText);
String vcf = new VCardWriter().write(vcard);
VCardProperty email = vcard.first("EMAIL");   // case-insensitive
```

Writer always emits `BEGIN:VCARD` / `VERSION:4.0` / `END:VCARD`. BEGIN/END/VERSION are not stored on the AST.

### jCard

```java
VCard vcard = new JCardReader().read(jcardJson);
String jcard = new JCardWriter().write(vcard);
```

Then convert if you need a `Card`: `converter.toJsContact(vcard)`.

### Convert

```java
CardConverter conv = Rfc9555CardConverter.getInstance();
Card card = conv.toJsContact(vcard);   // missing UID → stable generated uid
VCard back = conv.toVCard(card);
```

Import path: reader → `toJsContact` → work on `Card`. Export path: `toVCard` → writer.

### Address book

```java
AddressBook book = new AddressBook();
book.addAddressObject("jane.vcf", card);   // href, Card; etag unset
book.findByHref("jane.vcf");
book.findByUid(card.getUid());
String json = new AddressBookWriter().write(book);
```

## Packages (do not search the tree for these)

| Package | Open for |
|---|---|
| `org.ietf.rfc.jscontact` | `Card` and nested types |
| `org.ietf.rfc.jscontact.util` | `CardReader`, `CardWriter` |
| `org.ietf.rfc.vcard` | `VCard`, `VCardProperty` |
| `org.ietf.rfc.vcard.util` | `VCardReader`, `VCardWriter` |
| `org.ietf.rfc.jcard.util` | `JCardReader`, `JCardWriter` |
| `org.ietf.rfc.convert` | `CardConverter`, `Rfc9555CardConverter` |
| `org.ietf.rfc.carddav` | `AddressBook`, `AddressObject` |
| `org.ietf.rfc.carddav.util` | `AddressBookReader`, `AddressBookWriter` |

## Off the rails

| Problem | Then |
|---|---|
| Why a rule exists | [Requirements](#requirements) below |
| Human-oriented how | `docs/developer-guide.md` |
| Spec text | `docs/rfc/rfc9553.txt` (JSContact), `rfc6350.txt` (vCard), `rfc7095.txt` (jCard), `rfc9555.txt` (convert), `rfc6352.txt` (CardDAV), `rfc9554.txt` / `rfc6868.txt` (vCard updates / param encoding) |
| Changing this module | [Requirements](#requirements) below |

## Requirements

Constraints for anyone **editing this library**. Consumers do not need this section.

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

Therefore: store `Map<String, T>` as the RFC does. Getters/setters remain the JSON-B surface (`@JsonbTransient` on helpers). Add methods live outside the Accessors fold: `addEmail`, `putEmail(id, …)`, `removeEmail`, value iterators, `primaryEmail`, and the same pattern on other maps and on the vCard property list. Map and list getters return empty mutable collections, never null. Pair them with `has*` helpers that inspect the field without allocating, so converters and equals can treat unset as null.

Applies to: JSContact and vCard types.
Learned: 2026-12-21.

## Convenience accessors are allowed; RFC shape is not

We do this because this library is not a frozen implementation, and persistence and callers need presence checks and similar helpers, but the wire and in-memory maps must stay RFC-faithful.

Therefore: add `has*`, enums of registered tokens, and other convenience methods when they help a consumer. Do not change Id-keyed maps, omit-unset JSON, or unknown-token preservation to make persistence easier.

Applies to: JSContact types and JSON-B config.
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

## AGENTS.md is the how

We do this because an agent will begin with how and only look for why if it goes off the rails. Building this library is done; the next agent is a consumer. A parallel cheat sheet would compete with the file agents already open first.

Therefore: this file leads with use (task → call, do/don't, recipes). Requirements stay below for edits to this module. Do not keep `docs/agent-cheat-sheet.md`. Do not require RFC re-reads for ordinary use.

Applies to: `AGENTS.md`.
Learned: 2026-12-21.
