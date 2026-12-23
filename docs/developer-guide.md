# Developer guide — lib-ietf-carddav

How vCard and CardDAV fit together, how to think about this library, and how to read and write cards.

Agents: [AGENTS.md](../AGENTS.md).

## Who this is for

Someone who has a `.vcf` file, a CardDAV-shaped address book, or a jCard JSON document, and needs an in-memory Java model. This jar is the vCard / CardDAV compatibility stack.

## What vCard and CardDAV are

**vCard 4** (RFC 6350) is a text document:

```text
BEGIN:VCARD
VERSION:4.0
FN:Jane Doe
EMAIL:jane@example.com
END:VCARD
```

Properties are a list (`FN`, `EMAIL`, `TEL`, `ADR`, …), each with a name, optional group, parameters (`TYPE=work`), and a value. The same property name may appear more than once. That list is the AST: `VCard` plus `VCardProperty`. RFC 9554 additions (CREATED, GRAMGENDER, LANGUAGE, PRONOUNS, SOCIALPROFILE, extra N/ADR components) are ordinary properties and structured values on that list, not a second type graph.

**jCard** (RFC 7095) is JSON over that same AST. A jCard reader returns a `VCard`. A jCard writer takes a `VCard`. It is the array form `["vcard", [ …properties… ]]`, not a second contact type.

**CardDAV** (RFC 6352) is HTTP + WebDAV for address books. Each contact is a resource whose body is a vCard. This library models the address book (`AddressBook` of `AddressObject`s). `AddressObject.href` is the resource id (often the filename, `jane.vcf`). The body is `VCard`. This jar does not implement OPTIONS, REPORT, MKCOL, or HTTP.

```text
  .vcf / vCard text     jCard JSON
           \               /
            \             /
             v           v
              VCard AST
             AddressBook / AddressObject
```

## How to think about it

**Keep CardDAV state on `VCard`.**

**Two identities.** `AddressObject.href` is the CardDAV resource id. The vCard UID is `firstValue("UID")`. They are not interchangeable.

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

## Spec text

Copies live under `docs/rfc/`: `rfc6350.txt`, `rfc6352.txt`, `rfc6868.txt`, `rfc7095.txt`, `rfc9554.txt`.
