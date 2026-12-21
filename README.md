# lib-carddav

In-memory contact types and codecs for a CRM and a later CardDAV server.

JSContact (`Card`, RFC 9553) is the canonical contact. vCard 4 and jCard are
interchange formats. RFC 9555 converts between the in-memory models. A thin
CardDAV wrapper models an address-book collection of address objects.

## Packages

| Package | Role |
|---|---|
| `org.ietf.rfc.jscontact` | Canonical `Card` graph |
| `org.ietf.rfc.vcard` | vCard 4 property-list AST |
| `org.ietf.rfc.jcard` | jCard reader/writer over the vCard AST |
| `org.ietf.rfc.carddav` | `AddressBook` / `AddressObject` |
| `org.ietf.rfc.convert` | RFC 9555 `CardConverter` |

## I/O

Each top-level object has a reader and a writer:

- `CardReader` / `CardWriter` — JSContact JSON
- `VCardReader` / `VCardWriter` — vCard 4 text
- `JCardReader` / `JCardWriter` — RFC 7095 JSON
- `AddressBookReader` / `AddressBookWriter` — JSON wrapping Cards

## Held this pass

xCard (RFC 6351) codecs, CardDAV HTTP/WebDAV, and JPA persistence.

## License

Apache License 2.0. See `LICENSE.txt`.
