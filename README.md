# lib-carddav

**Java types and codecs for contacts** — the IETF formats already used in most major identity systems (iCloud, Google, Outlook/Exchange `.vcf`, Android and iOS address books, Fastmail, Nextcloud, and the CRM/directory behind them).

Build a JSContact `Card`, read and write it as JSON, convert it to vCard 4 or jCard, and keep a collection of those cards in a thin CardDAV address book. Not a CardDAV server. Not a database. In-memory RFC models you can persist or serve later.

| You can | With |
|---|---|
| Create and mutate a contact | `org.ietf.rfc.jscontact.Card` |
| Read / write JSContact JSON | `CardReader` / `CardWriter` |
| Read / write vCard 4 text | `VCardReader` / `VCardWriter` |
| Read / write jCard JSON | `JCardReader` / `JCardWriter` (over the vCard AST) |
| Convert JSContact ↔ vCard | `CardConverter` (RFC 9555) |
| Model an address book | `AddressBook` / `AddressObject` |

How to build, read, write, and convert: **[Developer guide](docs/developer-guide.md)**.  
Agents: start at **[AGENTS.md](AGENTS.md)** (how). Requirements at the bottom of that file are why, for edits to this module.

## Why this is relevant

Contacts are a first-class object in almost every identity system: the phone address book, the mail client, the CRM, the company directory, the sync account behind “Contacts” on iOS and Android. Those systems already speak a small IETF stack.

**vCard** is the interchange format. Export a `.vcf`, attach a contact to mail, import into Outlook, Google, Apple, or a phone — that payload is RFC 6350 (and older siblings). It is the lingua franca of person records the same way iCalendar is for events.

**CardDAV** is how many of those address books sync. iCloud Contacts, Google Contacts (CardDAV), Fastmail, Nextcloud, SOGo, and a long tail of groupware expose a collection of address-object resources over WebDAV. A later server in this family is meant to sit in that company: our analogue of iCloud or Active Directory contacts.

**JSContact** is the IETF JSON contact model (RFC 9553) for the same data: unambiguous types, Id-keyed maps, no content-line parser in the hot path. New APIs (including JMAP contacts) are aimed here. This library treats `Card` as the in-memory source of truth and keeps vCard/jCard as codecs plus RFC 9555 conversion, so a CRM can work in JSON objects and still round-trip what the rest of the world already stores.

If you are building identity, CRM, or a contacts service in Java, this is the RFC-shaped model those systems already depend on — not a private person DTO you will have to map again later.

## Why this shape

A CRM wants a contact it can code against. A later CardDAV server wants the same contact behind a resource URL. Those two jobs share one in-memory graph.

**JSContact `Card` (RFC 9553) is that graph.** Multi-valued properties are Id-keyed maps, as the RFC stores them. Helpers (`addEmail`, `primaryEmail`, …) sit off the JSON-B wire. Timestamps are `Instant`. Language tags are `Locale`.

vCard 4 and jCard are interchange, not a second source of truth. RFC 9555 converts between the in-memory ASTs; unknown pieces ride the RFC escape hatches instead of being dropped. jCard does not have its own contact type — it is JSON over the vCard AST.

RFC 6352 lets a server advertise more than one address-data media type. That polymorphism is content negotiation at HTTP, not a type hierarchy on the resource. `AddressObject` therefore holds a `Card`. A later server picks a codec from `Accept`. There is no `AbstractCard`.

## What this library includes

- Full in-memory JSContact `Card` graph and JSON-B codecs (`application/jscontact+json`)
- vCard 4 property-list AST, text codec (folding, TEXT escaping, RFC 6868 parameter encoding), and RFC 9554 extensions used in conversion
- jCard reader/writer on that same AST
- RFC 9555 conversion both ways (`VCard` ↔ `Card`)
- Thin CardDAV collection: `AddressBook` of `AddressObject` (href, etag, card) — logical model only

**This pass does not include** xCard (RFC 6351) codecs, CardDAV HTTP/WebDAV (OPTIONS, REPORT, MKCOL, filters), or JPA persistence.

## RFCs

Plain-text copies live in [`docs/rfc/`](docs/rfc/). Implemented here means in-memory types and codecs, not a protocol stack.

| RFC | Name | In this library | Source |
|---:|---|---|---|
| [6350](https://www.rfc-editor.org/rfc/rfc6350.html) | vCard Format Specification | vCard 4 AST and text reader/writer | [rfc6350.txt](docs/rfc/rfc6350.txt) |
| [6352](https://www.rfc-editor.org/rfc/rfc6352.html) | CardDAV: vCard Extensions to WebDAV | Address-book collection and address-object resource (no HTTP) | [rfc6352.txt](docs/rfc/rfc6352.txt) |
| [6868](https://www.rfc-editor.org/rfc/rfc6868.html) | Parameter Value Encoding in iCalendar and vCard | Caret-escapes in vCard parameters | [rfc6868.txt](docs/rfc/rfc6868.txt) |
| [7095](https://www.rfc-editor.org/rfc/rfc7095.html) | jCard: The JSON Format for vCard | jCard reader/writer over the vCard AST | [rfc7095.txt](docs/rfc/rfc7095.txt) |
| [9553](https://www.rfc-editor.org/rfc/rfc9553.html) | JSContact: A JSON Representation of Contact Data | Canonical `Card` graph and JSON codecs | [rfc9553.txt](docs/rfc/rfc9553.txt) |
| [9554](https://www.rfc-editor.org/rfc/rfc9554.html) | vCard Format Extensions for JSContact | vCard additions used by conversion (ADR/N, CREATED, pronouns, …) | [rfc9554.txt](docs/rfc/rfc9554.txt) |
| [9555](https://www.rfc-editor.org/rfc/rfc9555.html) | JSContact: Converting from and to vCard | `CardConverter` both directions | [rfc9555.txt](docs/rfc/rfc9555.txt) |

RFC 6351 (xCard) is in [`docs/rfc/rfc6351.txt`](docs/rfc/rfc6351.txt) and is **held**.

## Packages

| Package | Role |
|---|---|
| `org.ietf.rfc.jscontact` | Canonical `Card` graph |
| `org.ietf.rfc.vcard` | vCard 4 property-list AST |
| `org.ietf.rfc.jcard` | jCard reader/writer over the vCard AST |
| `org.ietf.rfc.convert` | RFC 9555 `CardConverter` |
| `org.ietf.rfc.carddav` | `AddressBook` / `AddressObject` |

Maven coordinates: `org.ietf.rfc:lib-carddav:1.0.0`. JDK 11. JSON-B and JSON-P APIs are `provided`; you supply an implementation at runtime (tests use Yasson and Parsson).

## License

Apache License 2.0. See [`LICENSE.txt`](LICENSE.txt).
