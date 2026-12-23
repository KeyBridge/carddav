# Developer guide — lib-ietf-carddav

How vCard and CardDAV fit together, how to think about this library, and how to read and write cards.

Agents: [AGENTS.md](../AGENTS.md). JSContact and RFC 9555: [`lib-jscontact`](../../jmap/lib-jscontact/). JMAP family: [`../jmap/README.md`](../../jmap/README.md).

## Who this is for

Someone who has a `.vcf` file, a CardDAV-shaped address book, or a jCard JSON document, and needs an in-memory Java model. This jar is the vCard stack. JSContact `Card` lives in `lib-jscontact`.

## What vCard and CardDAV are

**vCard 4** (RFC 6350) is a text document:

```text
BEGIN:VCARD
VERSION:4.0
FN:Jane Doe
EMAIL:jane@example.com
END:VCARD
```

Properties are a list (`FN`, `EMAIL`, `TEL`, `ADR`, …), each with a name, optional group, parameters (`TYPE=work`), and a value. The same property name may appear more than once. That list is the AST: `VCard` plus `VCardProperty`.

**jCard** (RFC 7095) is JSON over that same AST. A jCard reader returns a `VCard`. A jCard writer takes a `VCard`.

**CardDAV** (RFC 6352) is HTTP + WebDAV for address books. Each contact is a resource whose body is a vCard. This library models the address book (`AddressBook` of `AddressObject`s). `AddressObject.href` is the resource id (often the filename, `jane.vcf`). The body is `VCard`.

```text
  .vcf / vCard text     jCard JSON
           \               /
            \             /
             v           v
              VCard AST
             AddressBook / AddressObject
```

JSContact conversion is `Rfc9555CardConverter` in `lib-jscontact`.

## How to think about it

**Keep CardDAV state on `VCard`.** Convert to JSContact at the edge, in `lib-jscontact`, when a caller needs a `Card`.

**Two identities.** `AddressObject.href` is the CardDAV resource id. The vCard UID is `firstValue("UID")`.

**jCard and JSContact.** jCard is `["vcard", [ …properties… ]]`. JSContact is `{ "@type": "Card", "uid": …, "emails": { … } }`. Different RFCs, different jars.

**Property lookup is case-insensitive** (`vcard.first("EMAIL")` matches `email`). The writer always emits `BEGIN:VCARD`, `VERSION:4.0`, properties, `END:VCARD`.

## vCard 4

```java
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.util.VCardReader;
import org.ietf.rfc.vcard.util.VCardWriter;

String text = "BEGIN:VCARD\r\nVERSION:4.0\r\nFN:Jane Doe\r\nEMAIL:jane@example.com\r\nEND:VCARD\r\n";
VCard vcard = new VCardReader().read(text);
String again = new VCardWriter().write(vcard);

VCard built = new VCard();
built.addProperty("FN", "Jane Doe");
built.addProperty("EMAIL", "jane@example.com");
```

## jCard

```java
import org.ietf.rfc.jcard.util.JCardReader;
import org.ietf.rfc.jcard.util.JCardWriter;
import org.ietf.rfc.vcard.VCard;

VCard fromJson = new JCardReader().read(jcardJson);
String jcardJson = new JCardWriter().write(fromJson);
```

## Address book

`AddressObject` body is `VCard`. `href` is the CardDAV resource id.

```java
import org.ietf.rfc.carddav.AddressBook;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.carddav.util.AddressBookReader;
import org.ietf.rfc.carddav.util.AddressBookWriter;

AddressBook book = new AddressBook();
book.addAddressObject("jane.vcf", vcard);
String json = new AddressBookWriter().write(book);
AddressBook again = new AddressBookReader().read(json);
```

Address-book JSON uses `CardDavJsonb` and embeds vCard text in the object.

## Convert to JSContact

Use `org.ietf.rfc:jscontact` (`Rfc9555CardConverter`). Read vCard text here, convert there:

```java
import org.ietf.rfc.convert.Rfc9555CardConverter;
import org.ietf.rfc.jscontact.Card;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.util.VCardReader;

VCard vcard = new VCardReader().read(text);
Card card = Rfc9555CardConverter.getInstance().toJsContact(vcard);
```

## Maven

Coordinates: `org.ietf.rfc:ietf-carddav:2.0.0-SNAPSHOT`. JDK 11. Parent: `keybridge-lib` 1.3.0. JSON-B / JSON-P APIs are `provided`.

```xml
<dependency>
  <groupId>org.ietf.rfc</groupId>
  <artifactId>ietf-carddav</artifactId>
  <version>2.0.0-SNAPSHOT</version>
</dependency>
```

```bash
mvn -f pom.xml test
```

## Related libraries

| Need | Open |
|---|---|
| JSContact Card and RFC 9555 | `~/Workspace/lib/oss/jmap/lib-jscontact` |
| JMAP protocol | `~/Workspace/lib/oss/jmap/lib-jmap` |
| Spec text | `docs/rfc/rfc6350.txt`, `rfc6352.txt`, `rfc7095.txt` |
