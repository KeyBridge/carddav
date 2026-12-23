# lib-ietf-carddav

How to **use** this library. Path: `~/Workspace/lib/oss/lib-ietf-carddav`. Canonical type is `org.ietf.rfc.vcard.VCard`. JSContact is `~/Workspace/lib/oss/jmap/lib-jscontact`. Why lives under [Requirements](#requirements).

Maven: `org.ietf.rfc:ietf-carddav:2.0.0-SNAPSHOT`. JDK 11. JSON-B/JSON-P APIs are `provided`. JUnit 4 via `mvn test`. No `record`.

Docs: [README.md](README.md), [developer guide](docs/developer-guide.md). JMAP family: `~/Workspace/lib/oss/jmap/README.md`.

```text
.vcf / vCard text  <-->  VCard AST  <-->  jCard JSON
                         AddressBook / AddressObject (body is VCard)
```

## Task → call

| Task | Call |
|---|---|
| Create / mutate a vCard | `new VCard()` then `addProperty` |
| `.vcf` / vCard 4 text | `VCardReader` / `VCardWriter` |
| jCard JSON | `JCardReader` / `JCardWriter` (returns/takes `VCard`) |
| Address book | `AddressBook` + `AddressObject` (body is `VCard`) |

JSContact JSON and RFC 9555 conversion: `org.ietf.rfc:jscontact`.

## Do

- Keep CardDAV state on `VCard`. Convert to JSContact at the edge in lib-jscontact.
- Address-book identity: `AddressObject.href` is the resource id. vCard UID is `firstValue("UID")`.

## Do not

- Do not depend on `lib-jscontact` or `lib-jmap`.
- Do not put `org.ietf.rfc.jscontact.Card` on `AddressObject`.
- Do not implement CardDAV HTTP (OPTIONS, REPORT, MKCOL), xCard, or JPA here.
- Do not add JUnit 5.

## Packages (do not search the tree for these)

| Package | Open for |
|---|---|
| `org.ietf.rfc.vcard` | `VCard`, `VCardProperty` |
| `org.ietf.rfc.vcard.util` | `VCardReader`, `VCardWriter` |
| `org.ietf.rfc.jcard.util` | `JCardReader`, `JCardWriter` |
| `org.ietf.rfc.carddav` | `AddressBook`, `AddressObject` |
| `org.ietf.rfc.carddav.util` | `AddressBookReader`, `AddressBookWriter` |

## Off the rails

| Problem | Then |
|---|---|
| Why a rule exists | [Requirements](#requirements) below |
| Spec text | `docs/rfc/rfc6350.txt`, `rfc6352.txt`, `rfc7095.txt` |
| How vCard / CardDAV works | [docs/developer-guide.md](docs/developer-guide.md) |
| JSContact / RFC 9555 | `~/Workspace/lib/oss/jmap/lib-jscontact` |

## Requirements

## This library is vCard and CardDAV only

We do this because JSContact is a standalone JSON format used by CRM and JMAP Contacts, and CardDAV (RFC 6352) speaks vCard. Mixing them in this jar forced JMAP and CRM to take a CardDAV dependency.

Therefore: vCard AST, jCard, and AddressObject/AddressBook only. Address-object body is `VCard`. No `org.ietf.rfc.jscontact`. No RFC 9555. No Maven dependency on jscontact.

Applies to: this library.
Learned: 2026-12-23.

## This library is in-memory only

We do this because persistence and CardDAV HTTP belong in later modules.

Therefore: no JPA, database, or protocol handlers. Types, readers/writers, and JUnit 4 `mvn test` round-trips only.

Applies to: this library.
Learned: 2026-12-23.
