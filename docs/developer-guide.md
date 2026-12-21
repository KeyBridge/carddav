# Developer guide

How to build this module and how to read, write, and convert contacts.

If you only need the one-glance picture (what this is, what you can do, which RFCs), start at the [README](../README.md). This page is the how. Agents: start at [AGENTS.md](../AGENTS.md).

## What you are holding

One in-memory contact: JSContact `Card`. Two interchange formats on a parallel vCard AST: vCard 4 text and jCard JSON. One converter between those worlds. A thin address-book collection of cards.

```text
  .vcf / vCard text     jCard JSON
           \               /
            \             /
             v           v
              VCard AST  -------- RFC 9555 ------->  Card  <--- JSContact JSON
             (property list)      CardConverter      (Id maps)
```

Call the **reader/writer** for the format you have. Call **`CardConverter`** only when you must change model. Do not copy fields by hand.

## Build

Coordinates: `org.ietf.rfc:lib-carddav:1.0.0`. Language: JDK 11. Parent: `keybridge-lib` 1.3.0.

```xml
<dependency>
  <groupId>org.ietf.rfc</groupId>
  <artifactId>lib-carddav</artifactId>
  <version>1.0.0</version>
</dependency>
```

JSON-B and JSON-P APIs are **provided**. You supply implementations at runtime. Tests in this module use Eclipse Yasson and Parsson.

From the module directory:

```bash
mvn -f pom.xml test
```

The IDE compiles during co-development. Readers and writers plus the friendly accessors (`addEmail`, `primaryEmail`, …) are the surfaces the tests prove.

## JSContact

Canonical type: `org.ietf.rfc.jscontact.Card` (RFC 9553). Media type: `application/jscontact+json`.

`uid` and `version` are mandatory on the wire. `Card.getInstance(uid)` sets both (`version` is `"1.0"`). Multi-valued properties are `Map<String, T>` keyed by RFC 9553 Id. Getters never return null — they allocate an empty map or list. `add*` generates an Id; `put*(id, …)` uses yours; `primary*` picks the lowest `pref` (1 is most preferred).

```java
import org.ietf.rfc.jscontact.Card;
import org.ietf.rfc.jscontact.EmailAddress;
import org.ietf.rfc.jscontact.Name;
import org.ietf.rfc.jscontact.util.CardReader;
import org.ietf.rfc.jscontact.util.CardWriter;

Card card = Card.getInstance("urn:uuid:f81d4fae-7dec-11d0-a765-00a0c91e6bf6");

Name name = new Name();
name.setFull("Jane Doe");
card.setName(name);

EmailAddress email = new EmailAddress();
email.setAddress("jane@example.com");
card.addEmail(email);           // generates an Id
EmailAddress work = card.primaryEmail();

String json = new CardWriter().write(card);
Card roundTrip = new CardReader().read(json);
```

`CardReader` / `CardWriter` also take `Reader` / `Writer` and `InputStream` / `OutputStream`. They do not close those streams. Unset fields are omitted from JSON. UTCDateTime is `Instant` (RFC 3339, uppercase, offset `Z`). Language is `Locale`.

Unknown vCard material that survived conversion lives on `vCardProps`, `vCardParams`, and `vCardName` (RFC 9555). Leave it there if you round-trip.

## vCard 4

Type: `org.ietf.rfc.vcard.VCard` — an ordered list of `VCardProperty`. Not the CRM contact. Use it when the file or peer is `.vcf`.

```java
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.util.VCardReader;
import org.ietf.rfc.vcard.util.VCardWriter;

String text = "BEGIN:VCARD\r\nVERSION:4.0\r\nFN:Jane Doe\r\nEMAIL:jane@example.com\r\nEND:VCARD\r\n";
VCard vcard = new VCardReader().read(text);
String again = new VCardWriter().write(vcard);
```

The writer always emits `BEGIN:VCARD`, `VERSION:4.0`, then properties, then `END:VCARD`, folded at 75 octets, CRLF line ends. BEGIN/END/VERSION on the AST are not stored by the reader and not written again. Property lookup is case-insensitive (`vcard.first("EMAIL")`, `vcard.properties("TEL")`). Structured values (N, ADR, ORG, …) are lists of components. Incomplete dates stay `DateAndOrTime`, not a fake `LocalDate`.

Charset is UTF-8. vCard 2.1/3 quoted-printable is not supported.

## jCard

Same AST as vCard. `JCardReader` / `JCardWriter` are RFC 7095 JSON over that AST — there is no third contact type.

```java
import org.ietf.rfc.jcard.util.JCardReader;
import org.ietf.rfc.jcard.util.JCardWriter;
import org.ietf.rfc.vcard.VCard;

VCard fromJson = new JCardReader().read(jcardJson);
String jcardJson = new JCardWriter().write(fromJson);
```

The document is `["vcard", [ properties… ]]`. VERSION is mandatory in jCard, always emitted first as `"4.0"`, and not stored on the AST.

To reach JSContact: read jCard → `VCard` → `CardConverter.toJsContact`. The reverse is `toVCard` then `JCardWriter`.

## Convert (RFC 9555)

```java
import org.ietf.rfc.convert.CardConverter;
import org.ietf.rfc.convert.Rfc9555CardConverter;
import org.ietf.rfc.jscontact.Card;
import org.ietf.rfc.vcard.VCard;

CardConverter conv = Rfc9555CardConverter.getInstance();
Card card = conv.toJsContact(vcard);
VCard back = conv.toVCard(card);
```

The converter is stateless. A vCard without UID gets a stable generated `Card.uid` (same vCard → same uid), not a random UUID. PROP-ID becomes the JSContact map Id; on the way back, every multi-valued property gets PROP-ID. Unmapped pieces use `vCardProps` / `vCardParams` / `vCardName` (and the reverse JSPROP path). Do not invent a private field mapping.

Typical import: `VCardReader` or `JCardReader` → `toJsContact` → work on `Card`. Typical export: `toVCard` → `VCardWriter` or `JCardWriter`.

## Address book

`AddressBook` is a collection. `AddressObject` is one child: `href` (CardDAV resource id), `etag`, and a JSContact `Card`. RFC 6352’s extra media types are a later HTTP concern; the body here is always `Card`.

```java
import org.ietf.rfc.carddav.AddressBook;
import org.ietf.rfc.carddav.util.AddressBookReader;
import org.ietf.rfc.carddav.util.AddressBookWriter;

AddressBook book = new AddressBook();
book.setHref("/addressbooks/jane/");
book.addAddressObject("card-1.vcf", card);

String json = new AddressBookWriter().write(book);
AddressBook roundTrip = new AddressBookReader().read(json);

book.findByHref("card-1.vcf");
book.findByUid(card.getUid());   // CRM helper, not the protocol id
```

`findByUid` / `duplicateUids` enforce the RFC 6352 “UID unique in the collection” rule on `Card.uid`. Protocol identity remains `href`.

No OPTIONS, REPORT, MKCOL, or WebDAV properties in this module.

## Conventions that surprise once

| Fact | Why |
|---|---|
| Map getters return empty, never null | Callers mutate; JSON-B still omits unset when you never touch the getter |
| `addEmail` is not on the wire | `@JsonbTransient` helpers; the map is the RFC property |
| `Instant` / `Locale` in memory | RFC strings only at the codec |
| jCard shares `VCard` | RFC 7095 is a JSON encoding of vCard, not a third model |
| `AddressObject` is pinned to `Card` | Canonical contact; conversion is codecs, not a type hierarchy |

## Held

xCard (RFC 6351) codecs, CardDAV HTTP/WebDAV, JPA. RFC texts for this pass (and xCard) are in [`rfc/`](rfc/).
