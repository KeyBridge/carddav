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
package org.ietf.rfc.convert;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.ietf.rfc.jscontact.Address;
import org.ietf.rfc.jscontact.AddressComponent;
import org.ietf.rfc.jscontact.Anniversary;
import org.ietf.rfc.jscontact.Card;
import org.ietf.rfc.jscontact.EmailAddress;
import org.ietf.rfc.jscontact.JCardProp;
import org.ietf.rfc.jscontact.Link;
import org.ietf.rfc.jscontact.Media;
import org.ietf.rfc.jscontact.Name;
import org.ietf.rfc.jscontact.NameComponent;
import org.ietf.rfc.jscontact.Nickname;
import org.ietf.rfc.jscontact.Note;
import org.ietf.rfc.jscontact.OnlineService;
import org.ietf.rfc.jscontact.OrgUnit;
import org.ietf.rfc.jscontact.Organization;
import org.ietf.rfc.jscontact.PartialDate;
import org.ietf.rfc.jscontact.Phone;
import org.ietf.rfc.jscontact.Relation;
import org.ietf.rfc.jscontact.Timestamp;
import org.ietf.rfc.jscontact.Title;
import org.ietf.rfc.jscontact.type.Kind;
import org.ietf.rfc.jscontact.util.IdUtility;
import org.ietf.rfc.vcard.DateAndOrTime;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.VCardParameter;
import org.ietf.rfc.vcard.VCardProperty;
import org.ietf.rfc.vcard.type.VCardValueType;

/**
 * RFC 9555 implementation of {@link CardConverter}. Methods group by the RFC
 * 9555 section they implement.
 * <p>
 * Section 2 ({@link #toJsContact(VCard)}) walks the vCard property list.
 * {@link #convertProperty(Card, VCardProperty)} dispatches KIND (§2.4.2), FN
 * (§2.5.2), N (§2.5.5), NICKNAME (§2.5.6), PHOTO (§2.5.7), ANNIVERSARY / BDAY /
 * DEATHDATE (§2.5.1), ADR (§2.6.1), EMAIL (§2.7.1), IMPP / SOCIALPROFILE
 * (§2.7.2, §2.7.5), LANGUAGE (§2.7.4; LANG §2.7.3 is stored as Card
 * {@code language}, not {@code preferredLanguages}), TEL (§2.7.6), MEMBER (§2.9.3),
 * ORG (§2.9.4), RELATED (§2.9.5), TITLE / ROLE (§2.9.6), CATEGORIES (§2.11.1),
 * CREATED (§2.11.3), NOTE (§2.11.4), PRODID (§2.11.5), REV (§2.11.6), UID
 * (§2.11.8 / §2.1.1), and URL (§2.11.9). Unmapped properties become
 * {@code vCardProps} (RFC 9555 §2.15.1). Unmapped parameters become
 * {@code vCardParams} (RFC 9555 §2.15.2). IMPP / SOCIALPROFILE / TITLE / ROLE
 * / anniversary kind preserve {@code vCardName} (RFC 9555 §2.15.3).
 * <p>
 * Section 3 ({@link #toVCard(Card)}) applies the reverse: one vCard property
 * per Id-map entry, each with PROP-ID set to the map key (RFC 9555 §3.1,
 * §2.3.18). FN is {@code name.full}, else a derived display name with
 * DERIVED=TRUE, else the empty value (RFC 9555 §3.1). ADR is written as an
 * 18-component structured value (RFC 9554). {@code vCardProps} entries convert
 * back to vCard properties.
 * <p>
 * A missing vCard UID becomes a UUIDv5 of {@link #canonicalSeed(VCard)} (name,
 * group, and value in property order), not {@code UUID.randomUUID()} (RFC 9555
 * §2.1.1). When PROP-ID is absent, {@link IdUtility#nextId()} supplies a valid
 * RFC 9553 Id (RFC 9555 §2.1.2). TIMESTAMP values become {@link Instant};
 * LANGUAGE-TAG / Card {@code language} become {@link Locale}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Rfc9555CardConverter implements CardConverter {

  /**
   * Factory for the RFC 9555 converter.
   * <p>
   * Each call returns a new instance. The converter is stateless; instances
   * are interchangeable.
   *
   * @return a converter; never {@code null}
   */
  public static CardConverter getInstance() {
    return new Rfc9555CardConverter();
  }

  /**
   * {@inheritDoc}
   * <p>
   * Copies UID when present (RFC 9555 §2.1.1, §2.11.8). A missing or empty UID
   * becomes {@link IdUtility#uidFromSeed(String)} of {@link #canonicalSeed(VCard)},
   * so the same vCard yields the same uid. A {@code null} source yields an
   * empty Card whose uid is seeded from {@code "empty"}. Remaining properties
   * are dispatched by {@link #convertProperty(Card, VCardProperty)}.
   *
   * @param vCard source AST; {@code null} yields an empty Card with a generated
   *              uid
   * @return a Card; never {@code null}. {@code uid} is always set
   */
  @Override
  public Card toJsContact(VCard vCard) {
    Card card = new Card();
    if (vCard == null) {
      // RFC 9555 §2.1.1: generated uid MUST be stable for the same vCard
      card.setUid(IdUtility.uidFromSeed("empty"));
      return card;
    }
    String uid = vCard.firstValue("UID");
    if (uid == null || uid.isEmpty()) {
      card.setUid(IdUtility.uidFromSeed(canonicalSeed(vCard)));
    } else {
      card.setUid(uid);
    }
    for (VCardProperty p : vCard.getProperties()) {
      convertProperty(card, p);
    }
    return card;
  }

  /**
   * {@inheritDoc}
   * <p>
   * Writes UID, KIND (omitted when {@link Kind#INDIVIDUAL}), FN/N, emails,
   * phones, addresses, organizations, titles, nicknames, notes, CATEGORIES,
   * RELATED, online services, media and links, anniversaries, PRODID, CREATED,
   * REV, LANGUAGE, then reconstructs each {@code vCardProps} entry as a vCard
   * property (RFC 9555 §3.1, §2.15.1). A {@code null} source yields an empty
   * {@link VCard}.
   *
   * @param card source Card; {@code null} yields an empty VCard
   * @return a VCard AST; never {@code null}
   */
  @Override
  public VCard toVCard(Card card) {
    VCard v = new VCard();
    if (card == null) {
      return v;
    }
    if (card.getUid() != null) {
      v.addProperty("UID", card.getUid());
    }
    if (card.getKind() != null && !Kind.INDIVIDUAL.equals(card.getKind())) {
      v.addProperty("KIND", card.getKind());
    }
    writeName(v, card);
    writeEmails(v, card);
    writePhones(v, card);
    writeAddresses(v, card);
    writeOrgs(v, card);
    writeTitles(v, card);
    writeNicknames(v, card);
    writeNotes(v, card);
    writeKeywords(v, card);
    writeRelated(v, card);
    writeOnline(v, card);
    writeMedia(v, card);
    writeAnniversaries(v, card);
    if (card.getProdId() != null) {
      v.addProperty("PRODID", card.getProdId());
    }
    if (card.getCreated() != null) {
      VCardProperty created = new VCardProperty();
      created.setName("CREATED");
      created.setValueType(VCardValueType.TIMESTAMP);
      created.setTimestampValue(card.getCreated());
      v.addProperty(created);
    }
    if (card.getUpdated() != null) {
      VCardProperty rev = new VCardProperty();
      rev.setName("REV");
      rev.setValueType(VCardValueType.TIMESTAMP);
      rev.setTimestampValue(card.getUpdated());
      v.addProperty(rev);
    }
    if (card.getLanguage() != null) {
      v.addProperty("LANGUAGE", card.getLanguage().toLanguageTag());
    }
    for (JCardProp jp : card.getVCardProps()) {
      v.addProperty(fromJCardProp(jp));
    }
    return v;
  }

  /**
   * Dispatch one vCard property onto the Card (RFC 9555 Section 2).
   * <p>
   * UID, BEGIN, END, and VERSION are skipped here: UID was already applied in
   * {@link #toJsContact(VCard)}; BEGIN and END do not convert (RFC 9555
   * §2.4.1); VERSION is not stored on the Card (RFC 9555 §2.11.10 would place
   * it in {@code vCardProps}). LANGUAGE (RFC 9555 §2.7.4) and LANG (RFC 9555
   * §2.7.3) both set {@link Card#setLanguage(Locale)}; LANG is not converted
   * to {@code preferredLanguages}. Unmapped names, including extensions,
   * become {@code vCardProps} (RFC 9555 §2.15.1) rather than being dropped.
   *
   * @param card destination Card; never {@code null}
   * @param p    source property; a {@code null} name is ignored
   */
  private void convertProperty(Card card, VCardProperty p) {
    String n = p.nameUpper();
    if (n == null) {
      return;
    }
    switch (n) {
      case "UID":
      case "BEGIN":
      case "END":
      case "VERSION":
        break;
      case "KIND":
        if (p.textValue() != null) {
          card.setKind(p.textValue().toLowerCase(Locale.ROOT));
        }
        break;
      case "FN":
        convertFn(card, p);
        break;
      case "N":
        convertN(card, p);
        break;
      case "EMAIL":
        convertEmail(card, p);
        break;
      case "TEL":
        convertTel(card, p);
        break;
      case "ADR":
        convertAdr(card, p);
        break;
      case "ORG":
        convertOrg(card, p);
        break;
      case "TITLE":
      case "ROLE":
        convertTitle(card, p);
        break;
      case "NICKNAME":
        convertNickname(card, p);
        break;
      case "NOTE":
        convertNote(card, p);
        break;
      case "CATEGORIES":
        for (String kw : p.getTextValues()) {
          card.addKeyword(kw);
        }
        break;
      case "PRODID":
        card.setProdId(p.textValue());
        break;
      case "REV":
        card.setUpdated(timestampOf(p));
        break;
      case "CREATED":
        card.setCreated(timestampOf(p));
        break;
      case "LANGUAGE":
      case "LANG":
        if (p.textValue() != null) {
          card.setLanguage(Locale.forLanguageTag(p.textValue()));
        }
        break;
      case "PHOTO":
        convertPhoto(card, p);
        break;
      case "URL":
        convertUrl(card, p);
        break;
      case "IMPP":
      case "SOCIALPROFILE":
        convertOnline(card, p);
        break;
      case "BDAY":
      case "ANNIVERSARY":
      case "DEATHDATE":
        convertAnniversary(card, p);
        break;
      case "RELATED":
        convertRelated(card, p);
        break;
      case "MEMBER":
        if (p.textValue() != null) {
          card.addMember(p.textValue());
          card.setKind(Kind.GROUP);
        }
        break;
      default:
        // RFC 9555 §2.15.1: unknown properties survive as vCardProps
        card.addVCardProp(toJCardProp(p));
        break;
    }
  }

  /**
   * Convert FN to {@code name.full} (RFC 9555 §2.5.2).
   * <p>
   * The first FN without a competing {@code full} fills {@code Name.full}.
   * Further FN properties convert to {@code vCardProps} (RFC 9555 §2.15.1),
   * matching the “all other FN properties” rule in §2.5.2.
   *
   * @param card destination Card; never {@code null}
   * @param p    FN property; {@link VCardProperty#textValue()} is the full name
   */
  private void convertFn(Card card, VCardProperty p) {
    if (card.getName() == null) {
      card.setName(new Name());
    }
    if (card.getName().getFull() == null) {
      card.getName().setFull(p.textValue());
    } else {
      // extra FN survives as vCardProps, not a second full name
      card.addVCardProp(toJCardProp(p));
    }
  }

  /**
   * Convert N to {@link Name} components (RFC 9555 §2.5.5, Table 1).
   * <p>
   * Structured positions map to surname, given, given2, title, credential,
   * surname2, and generation (RFC 9554 seven-component N). Empty component
   * values are skipped. This implementation always sets {@code isOrdered} to
   * {@code true}; RFC 9555 §2.5.5 would set it from JSCOMPS (§3.3.1) instead.
   *
   * @param card destination Card; never {@code null}
   * @param p    N property; structured values are the seven N components
   */
  private void convertN(Card card, VCardProperty p) {
    Name name = card.getName() == null ? new Name() : card.getName();
    card.setName(name);
    name.setIsOrdered(Boolean.TRUE);
    List<List<String>> s = p.getStructuredValues();
    addNameParts(name, s, 0, "surname");
    addNameParts(name, s, 1, "given");
    addNameParts(name, s, 2, "given2");
    addNameParts(name, s, 3, "title");
    addNameParts(name, s, 4, "credential");
    addNameParts(name, s, 5, "surname2");
    addNameParts(name, s, 6, "generation");
  }

  /**
   * Append non-empty values from one N structured position as
   * {@link NameComponent} entries of the given kind (RFC 9555 §2.5.5 Table 1).
   *
   * @param name  destination Name; never {@code null}
   * @param s     structured N value; {@code null} or a short list is a no-op
   * @param index zero-based N component index in {@code 0..6}
   * @param kind  RFC 9553 NameComponent kind token ({@code surname},
   *              {@code given}, …); never {@code null}
   */
  private static void addNameParts(Name name, List<List<String>> s, int index, String kind) {
    if (s == null || index >= s.size()) {
      return;
    }
    for (String v : s.get(index)) {
      if (v == null || v.isEmpty()) {
        continue;
      }
      NameComponent c = new NameComponent();
      c.setKind(kind);
      c.setValue(v);
      name.addComponent(c);
    }
  }

  /**
   * Convert EMAIL to an {@link EmailAddress} in {@code emails} (RFC 9555
   * §2.7.1).
   * <p>
   * The Id is PROP-ID when present, otherwise a generated RFC 9553 Id (RFC
   * 9555 §2.1.2, §2.3.18). PREF and TYPE (home→private, work) become
   * {@code pref} and {@code contexts} (RFC 9555 §2.3.17, §2.3.22). Remaining
   * parameters go to {@code vCardParams} (RFC 9555 §2.15.2).
   *
   * @param card destination Card; never {@code null}
   * @param p    EMAIL property; {@link VCardProperty#textValue()} is the address
   */
  private void convertEmail(Card card, VCardProperty p) {
    EmailAddress e = new EmailAddress();
    e.setAddress(p.textValue());
    applyPrefContexts(e::setPref, e.getContexts(), p);
    copyUnknownParams(e.getVCardParams(), p);
    card.putEmail(idOf(p), e);
  }

  /**
   * Convert TEL to a {@link Phone} in {@code phones} (RFC 9555 §2.7.6).
   * <p>
   * The number is the TEL value. TYPE {@code work}/{@code home}/{@code private}
   * become contexts ({@code home} maps to {@code private}, RFC 9555 §2.3.22).
   * Other TYPE values become {@code features} (RFC 9555 Table 3). The default
   * vCard type {@code voice} is not stored as a feature (RFC 9555 §2.7.6: the
   * Phone features property is absent by default).
   *
   * @param card destination Card; never {@code null}
   * @param p    TEL property; {@link VCardProperty#textValue()} is the number
   */
  private void convertTel(Card card, VCardProperty p) {
    Phone phone = new Phone();
    phone.setNumber(p.textValue());
    applyPrefContexts(phone::setPref, phone.getContexts(), p);
    for (String type : typesOf(p)) {
      String t = type.toLowerCase(Locale.ROOT);
      if ("work".equals(t) || "home".equals(t) || "private".equals(t)) {
        if ("home".equals(t)) {
          t = "private";
        }
        phone.getContexts().put(t, Boolean.TRUE);
      } else if (!"voice".equals(t)) {
        // default voice is not stored as a feature (RFC 9555 Table 3)
        phone.getFeatures().put(t, Boolean.TRUE);
      }
    }
    copyUnknownParams(phone.getVCardParams(), p);
    card.putPhone(idOf(p), phone);
  }

  /**
   * Convert ADR to an {@link Address} in {@code addresses} (RFC 9555 §2.6.1,
   * Table 2).
   * <p>
   * RFC 9554 extends ADR to 18 structured components. Positions 0–6 are the
   * RFC 6350 components (post office box through country); positions 7–17 are
   * the RFC 9554 additions (room, apartment, floor, number, name, building,
   * block, subdistrict, district, landmark, direction). The RFC 6350
   * “extended address” and “street address” slots also map to
   * {@code apartment} and {@code name} for pre-9554 values. Empty component
   * values are skipped. {@code isOrdered} is set {@code true} (this
   * implementation does not parse JSCOMPS, RFC 9555 §3.3.1).
   *
   * @param card destination Card; never {@code null}
   * @param p    ADR property; structured values are the ADR components
   */
  private void convertAdr(Card card, VCardProperty p) {
    Address a = new Address();
    a.setIsOrdered(Boolean.TRUE);
    List<List<String>> s = p.getStructuredValues();
    // RFC 9554 ADR: pobox, ext, street, locality, region, code, country,
    // room, apartment, floor, streetnumber, streetname, building, block,
    // subdistrict, district, landmark, direction
    String[] kinds = {
      "postOfficeBox", "apartment", "name", "locality", "region", "postcode", "country",
      "room", "apartment", "floor", "number", "name", "building", "block",
      "subdistrict", "district", "landmark", "direction"
    };
    if (s != null) {
      for (int i = 0; i < s.size() && i < kinds.length; i++) {
        for (String v : s.get(i)) {
          if (v == null || v.isEmpty()) {
            continue;
          }
          AddressComponent c = new AddressComponent();
          c.setKind(kinds[i]);
          c.setValue(v);
          a.addComponent(c);
        }
      }
    }
    applyPrefContexts(a::setPref, a.getContexts(), p);
    copyUnknownParams(a.getVCardParams(), p);
    card.putAddress(idOf(p), a);
  }

  /**
   * Convert ORG to an {@link Organization} in {@code organizations} (RFC 9555
   * §2.9.4).
   * <p>
   * The first structured component is {@code name}; later components become
   * {@link OrgUnit} entries. A non-structured TEXT value is treated as the
   * organization name alone.
   *
   * @param card destination Card; never {@code null}
   * @param p    ORG property; structured or text value
   */
  private void convertOrg(Card card, VCardProperty p) {
    Organization org = new Organization();
    List<List<String>> s = p.getStructuredValues();
    if (s != null && !s.isEmpty()) {
      if (!s.get(0).isEmpty()) {
        org.setName(s.get(0).get(0));
      }
      for (int i = 1; i < s.size(); i++) {
        for (String u : s.get(i)) {
          if (u == null || u.isEmpty()) {
            continue;
          }
          OrgUnit unit = new OrgUnit();
          unit.setName(u);
          org.addUnit(unit);
        }
      }
    } else if (p.textValue() != null) {
      org.setName(p.textValue());
    }
    card.putOrganization(idOf(p), org);
  }

  /**
   * Convert TITLE or ROLE to a {@link Title} in {@code titles} (RFC 9555
   * §2.9.6).
   * <p>
   * ROLE sets {@code kind} to {@code role}; TITLE sets {@code kind} to
   * {@code title}. {@code vCardName} preserves the source property name (RFC
   * 9555 §2.15.3).
   *
   * @param card destination Card; never {@code null}
   * @param p    TITLE or ROLE property; {@link VCardProperty#textValue()} is
   *             the title name
   */
  private void convertTitle(Card card, VCardProperty p) {
    Title t = new Title();
    t.setName(p.textValue());
    t.setKind("ROLE".equals(p.nameUpper()) ? "role" : "title");
    t.setVCardName(p.getName());
    card.putTitle(idOf(p), t);
  }

  /**
   * Convert NICKNAME to one {@link Nickname} per text value (RFC 9555
   * §2.5.6).
   * <p>
   * PREF and TYPE convert via {@link #applyPrefContexts}. Each value gets its
   * own map entry (generated Id; NICKNAME is not PROP-ID keyed per value in
   * this implementation).
   *
   * @param card destination Card; never {@code null}
   * @param p    NICKNAME property; {@link VCardProperty#getTextValues()} may
   *             be multi-valued
   */
  private void convertNickname(Card card, VCardProperty p) {
    for (String n : p.getTextValues()) {
      Nickname nick = new Nickname();
      nick.setName(n);
      applyPrefContexts(nick::setPref, nick.getContexts(), p);
      card.addNickname(nick);
    }
  }

  /**
   * Convert NOTE to a {@link Note} in {@code notes} (RFC 9555 §2.11.4).
   *
   * @param card destination Card; never {@code null}
   * @param p    NOTE property; {@link VCardProperty#textValue()} is the note
   *             text
   */
  private void convertNote(Card card, VCardProperty p) {
    Note n = new Note();
    n.setNote(p.textValue());
    card.putNote(idOf(p), n);
  }

  /**
   * Convert PHOTO to a {@link Media} with {@code kind} {@code photo} (RFC 9555
   * §2.5.7).
   *
   * @param card destination Card; never {@code null}
   * @param p    PHOTO property; {@link VCardProperty#textValue()} is the URI
   */
  private void convertPhoto(Card card, VCardProperty p) {
    Media m = new Media();
    m.setKind("photo");
    m.setUri(p.textValue());
    card.putMedia(idOf(p), m);
  }

  /**
   * Convert URL to a {@link Link} in {@code links} (RFC 9555 §2.11.9).
   *
   * @param card destination Card; never {@code null}
   * @param p    URL property; {@link VCardProperty#textValue()} is the URI
   */
  private void convertUrl(Card card, VCardProperty p) {
    Link link = new Link();
    link.setUri(p.textValue());
    card.putLink(idOf(p), link);
  }

  /**
   * Convert IMPP or SOCIALPROFILE to an {@link OnlineService} (RFC 9555
   * §2.7.2, §2.7.5).
   * <p>
   * {@code vCardName} preserves IMPP versus SOCIALPROFILE (RFC 9555 §2.15.3).
   * SERVICE-TYPE becomes {@code service} (RFC 9555 §2.3.20); USERNAME becomes
   * {@code user} (RFC 9555 §2.3.24). The property value is stored as
   * {@code uri}.
   *
   * @param card destination Card; never {@code null}
   * @param p    IMPP or SOCIALPROFILE property
   */
  private void convertOnline(Card card, VCardProperty p) {
    OnlineService s = new OnlineService();
    s.setUri(p.textValue());
    s.setVCardName(p.getName());
    String service = p.parameter("SERVICE-TYPE");
    if (service != null) {
      s.setService(service);
    }
    String user = p.parameter("USERNAME");
    if (user != null) {
      s.setUser(user);
    }
    card.putOnlineService(idOf(p), s);
  }

  /**
   * Convert BDAY, ANNIVERSARY, or DEATHDATE to an {@link Anniversary} (RFC
   * 9555 §2.5.1).
   * <p>
   * Kind is {@code birth}, {@code wedding}, or {@code death} respectively. A
   * TIMESTAMP value becomes {@link Timestamp} (RFC 9555 §2.2.2); a complete
   * DATE or DATE-AND-OR-TIME becomes {@link PartialDate}. {@code vCardName}
   * preserves the source property (RFC 9555 §2.15.3).
   *
   * @param card destination Card; never {@code null}
   * @param p    BDAY, ANNIVERSARY, or DEATHDATE property
   */
  private void convertAnniversary(Card card, VCardProperty p) {
    Anniversary a = new Anniversary();
    if ("BDAY".equals(p.nameUpper())) {
      a.setKind("birth");
    } else if ("DEATHDATE".equals(p.nameUpper())) {
      a.setKind("death");
    } else {
      a.setKind("wedding");
    }
    if (p.getTimestampValue() != null) {
      Timestamp ts = new Timestamp();
      ts.setUtc(p.getTimestampValue());
      a.setDate(ts);
    } else if (p.getDateValue() != null) {
      LocalDate d = p.getDateValue();
      PartialDate pd = new PartialDate();
      pd.setYear(d.getYear());
      pd.setMonth(d.getMonthValue());
      pd.setDay(d.getDayOfMonth());
      a.setDate(pd);
    } else if (p.getDateAndOrTime() != null) {
      DateAndOrTime t = p.getDateAndOrTime();
      PartialDate pd = new PartialDate();
      pd.setYear(t.getYear());
      pd.setMonth(t.getMonth());
      pd.setDay(t.getDay());
      a.setDate(pd);
    }
    a.setVCardName(p.getName());
    card.putAnniversary(idOf(p), a);
  }

  /**
   * Convert RELATED to a {@link Relation} in {@code relatedTo} (RFC 9555
   * §2.9.5).
   * <p>
   * The property value is the map key; TYPE values become keys of
   * {@code relation}. When the value is absent, the generated property Id is
   * used as the key.
   *
   * @param card destination Card; never {@code null}
   * @param p    RELATED property
   */
  private void convertRelated(Card card, VCardProperty p) {
    Relation r = new Relation();
    for (String t : typesOf(p)) {
      r.getRelation().put(t.toLowerCase(Locale.ROOT), Boolean.TRUE);
    }
    String key = p.textValue() != null ? p.textValue() : idOf(p);
    card.putRelatedTo(key, r);
  }

  /**
   * Write FN and N from {@link Card#getName()} (RFC 9555 §3.1, reverse of
   * §2.5.2 and §2.5.5).
   * <p>
   * FN is mandatory in vCard. If {@code name} is absent, FN is the empty value
   * with DERIVED=TRUE. If {@code full} is set, that value is FN. Otherwise FN
   * is {@link Name#displayName()} with DERIVED=TRUE. N is emitted only when
   * components are present, as a 7-component structured value (RFC 9554).
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; never {@code null}
   */
  private void writeName(VCard v, Card card) {
    Name name = card.getName();
    if (name == null) {
      VCardProperty fn = VCardProperty.text("FN", "");
      fn.addParameter("DERIVED", "TRUE");
      v.addProperty(fn);
      return;
    }
    String full = name.getFull() != null ? name.getFull() : name.displayName();
    if (full == null) {
      full = "";
    }
    VCardProperty fn = VCardProperty.text("FN", full);
    if (name.getFull() == null) {
      fn.addParameter("DERIVED", "TRUE");
    }
    v.addProperty(fn);
    if (name.getComponents() != null && !name.getComponents().isEmpty()) {
      VCardProperty n = new VCardProperty();
      n.setName("N");
      n.setValueType(VCardValueType.TEXT);
      List<List<String>> s = emptyStructured(7);
      for (NameComponent c : name.getComponents()) {
        int idx = nIndex(c.getKind());
        if (idx >= 0 && c.getValue() != null) {
          s.get(idx).add(c.getValue());
        }
      }
      n.setStructuredValues(s);
      v.addProperty(n);
    }
  }

  /**
   * Write each {@code emails} entry as EMAIL with PROP-ID (RFC 9555 §2.7.1,
   * reverse; §3.1 requires PROP-ID = map key).
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getEmails()} is never {@code null}
   */
  private void writeEmails(VCard v, Card card) {
    for (Map.Entry<String, EmailAddress> e : card.getEmails().entrySet()) {
      EmailAddress a = e.getValue();
      VCardProperty p = new VCardProperty("EMAIL", a.getAddress());
      p.addParameter("PROP-ID", e.getKey());
      writePrefContexts(p, a.getPref(), a.getContexts());
      v.addProperty(p);
    }
  }

  /**
   * Write each {@code phones} entry as TEL with PROP-ID (RFC 9555 §2.7.6,
   * reverse; §3.1).
   * <p>
   * Phone {@code features} become TYPE parameters. Contexts and pref are
   * written by {@link #writePrefContexts}.
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getPhones()} is never {@code null}
   */
  private void writePhones(VCard v, Card card) {
    for (Map.Entry<String, Phone> e : card.getPhones().entrySet()) {
      Phone ph = e.getValue();
      VCardProperty p = new VCardProperty("TEL", ph.getNumber());
      p.addParameter("PROP-ID", e.getKey());
      writePrefContexts(p, ph.getPref(), ph.getContexts());
      for (String f : ph.getFeatures().keySet()) {
        p.addParameter("TYPE", f);
      }
      v.addProperty(p);
    }
  }

  /**
   * Write each {@code addresses} entry as ADR with PROP-ID (RFC 9555 §2.6.1,
   * reverse; §3.1).
   * <p>
   * The structured value always has 18 components (RFC 9554), including empty
   * slots. {@link #adrIndex(String)} places RFC 9554 kinds at positions 7–17;
   * {@code apartment} and {@code name} use the new-component indexes (8 and
   * 11), not the RFC 6350 extended/street slots.
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getAddresses()} is never {@code null}
   */
  private void writeAddresses(VCard v, Card card) {
    for (Map.Entry<String, Address> e : card.getAddresses().entrySet()) {
      Address a = e.getValue();
      VCardProperty p = new VCardProperty();
      p.setName("ADR");
      p.setValueType(VCardValueType.TEXT);
      p.addParameter("PROP-ID", e.getKey());
      List<List<String>> s = emptyStructured(18);
      if (a.getComponents() != null) {
        for (AddressComponent c : a.getComponents()) {
          int idx = adrIndex(c.getKind());
          if (idx >= 0 && c.getValue() != null) {
            s.get(idx).add(c.getValue());
          }
        }
      }
      p.setStructuredValues(s);
      writePrefContexts(p, a.getPref(), a.getContexts());
      v.addProperty(p);
    }
  }
  // ADR has 18 components (RFC 9554)

  /**
   * Write each {@code organizations} entry as ORG with PROP-ID (RFC 9555
   * §2.9.4, reverse; §3.1).
   * <p>
   * The first structured component is the organization name (empty string when
   * unset); each {@link OrgUnit} is a further component.
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getOrganizations()} is never {@code null}
   */
  private void writeOrgs(VCard v, Card card) {
    for (Map.Entry<String, Organization> e : card.getOrganizations().entrySet()) {
      Organization o = e.getValue();
      VCardProperty p = new VCardProperty();
      p.setName("ORG");
      p.addParameter("PROP-ID", e.getKey());
      List<List<String>> s = new ArrayList<>();
      List<String> name = new ArrayList<>();
      name.add(o.getName() == null ? "" : o.getName());
      s.add(name);
      for (OrgUnit u : o.getUnits()) {
        List<String> unit = new ArrayList<>();
        unit.add(u.getName());
        s.add(unit);
      }
      p.setStructuredValues(s);
      v.addProperty(p);
    }
  }

  /**
   * Write each {@code titles} entry as TITLE or ROLE with PROP-ID (RFC 9555
   * §2.9.6, reverse; §3.1).
   * <p>
   * Kind {@code role} selects ROLE; any other kind selects TITLE.
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getTitles()} is never {@code null}
   */
  private void writeTitles(VCard v, Card card) {
    for (Map.Entry<String, Title> e : card.getTitles().entrySet()) {
      Title t = e.getValue();
      String pname = "role".equalsIgnoreCase(t.getKind()) ? "ROLE" : "TITLE";
      VCardProperty p = new VCardProperty(pname, t.getName());
      p.addParameter("PROP-ID", e.getKey());
      v.addProperty(p);
    }
  }

  /**
   * Write each {@code nicknames} entry as NICKNAME with PROP-ID (RFC 9555
   * §2.5.6, reverse; §3.1).
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getNicknames()} is never {@code null}
   */
  private void writeNicknames(VCard v, Card card) {
    for (Map.Entry<String, Nickname> e : card.getNicknames().entrySet()) {
      VCardProperty p = new VCardProperty("NICKNAME", e.getValue().getName());
      p.addParameter("PROP-ID", e.getKey());
      v.addProperty(p);
    }
  }

  /**
   * Write each {@code notes} entry as NOTE with PROP-ID (RFC 9555 §2.11.4,
   * reverse; §3.1).
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getNotes()} is never {@code null}
   */
  private void writeNotes(VCard v, Card card) {
    for (Map.Entry<String, Note> e : card.getNotes().entrySet()) {
      VCardProperty p = new VCardProperty("NOTE", e.getValue().getNote());
      p.addParameter("PROP-ID", e.getKey());
      v.addProperty(p);
    }
  }

  /**
   * Write {@code keywords} as one CATEGORIES property (RFC 9555 §2.11.1,
   * reverse).
   * <p>
   * Map keys become the comma-separated CATEGORIES values. An empty map emits
   * nothing. CATEGORIES is not Id-keyed, so PROP-ID is not set.
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getKeywords()} is never {@code null}
   */
  private void writeKeywords(VCard v, Card card) {
    if (card.getKeywords().isEmpty()) {
      return;
    }
    VCardProperty p = new VCardProperty();
    p.setName("CATEGORIES");
    p.setTextValues(new ArrayList<>(card.getKeywords().keySet()));
    v.addProperty(p);
  }

  /**
   * Write each {@code relatedTo} entry as RELATED (RFC 9555 §2.9.5, reverse).
   * <p>
   * The map key is the RELATED value; relation tokens become TYPE parameters.
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getRelatedTo()} is never {@code null}
   */
  private void writeRelated(VCard v, Card card) {
    for (Map.Entry<String, Relation> e : card.getRelatedTo().entrySet()) {
      VCardProperty p = new VCardProperty("RELATED", e.getKey());
      if (e.getValue() != null) {
        for (String t : e.getValue().getRelation().keySet()) {
          p.addParameter("TYPE", t);
        }
      }
      v.addProperty(p);
    }
  }

  /**
   * Write each {@code onlineServices} entry as IMPP or SOCIALPROFILE with
   * PROP-ID (RFC 9555 §2.7.2, §2.7.5, reverse; §3.1).
   * <p>
   * {@code vCardName} selects the property name; IMPP is the default. SERVICE
   * and USERNAME parameters are written when set. The value prefers
   * {@code uri}, then {@code user}.
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getOnlineServices()} is never {@code null}
   */
  private void writeOnline(VCard v, Card card) {
    for (Map.Entry<String, OnlineService> e : card.getOnlineServices().entrySet()) {
      OnlineService s = e.getValue();
      String pname = s.getVCardName() != null ? s.getVCardName() : "IMPP";
      VCardProperty p = new VCardProperty(pname, s.getUri() != null ? s.getUri() : s.getUser());
      p.addParameter("PROP-ID", e.getKey());
      if (s.getService() != null) {
        p.addParameter("SERVICE-TYPE", s.getService());
      }
      if (s.getUser() != null) {
        p.addParameter("USERNAME", s.getUser());
      }
      v.addProperty(p);
    }
  }

  /**
   * Write {@code media} as PHOTO, SOUND, or LOGO and {@code links} as URL
   * (RFC 9555 §2.5.7, §2.11.7, §2.9.2, §2.11.9, reverse; §3.1).
   * <p>
   * Media kind {@code photo} selects PHOTO, {@code sound} selects SOUND, and
   * any other kind selects LOGO. Each property is URI-typed and carries
   * PROP-ID.
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; media and links maps are never {@code null}
   */
  private void writeMedia(VCard v, Card card) {
    for (Map.Entry<String, Media> e : card.getMedia().entrySet()) {
      Media m = e.getValue();
      String pname = "photo".equalsIgnoreCase(m.getKind()) ? "PHOTO"
          : "sound".equalsIgnoreCase(m.getKind()) ? "SOUND" : "LOGO";
      VCardProperty p = new VCardProperty(pname, m.getUri());
      p.setValueType(VCardValueType.URI);
      p.addParameter("PROP-ID", e.getKey());
      v.addProperty(p);
    }
    for (Map.Entry<String, Link> e : card.getLinks().entrySet()) {
      VCardProperty p = new VCardProperty("URL", e.getValue().getUri());
      p.setValueType(VCardValueType.URI);
      p.addParameter("PROP-ID", e.getKey());
      v.addProperty(p);
    }
  }

  /**
   * Write each {@code anniversaries} entry as BDAY, DEATHDATE, or ANNIVERSARY
   * with PROP-ID (RFC 9555 §2.5.1, reverse; §3.1).
   * <p>
   * Kind {@code birth} selects BDAY, {@code death} selects DEATHDATE, and any
   * other kind selects ANNIVERSARY. A {@link Timestamp} becomes TIMESTAMP; a
   * complete {@link PartialDate} becomes DATE; an incomplete PartialDate
   * becomes DATE-AND-OR-TIME (RFC 9555 §2.2.2).
   *
   * @param v    destination vCard; never {@code null}
   * @param card source Card; {@link Card#getAnniversaries()} is never {@code null}
   */
  private void writeAnniversaries(VCard v, Card card) {
    for (Map.Entry<String, Anniversary> e : card.getAnniversaries().entrySet()) {
      Anniversary a = e.getValue();
      String pname = "birth".equals(a.getKind()) ? "BDAY"
          : "death".equals(a.getKind()) ? "DEATHDATE" : "ANNIVERSARY";
      VCardProperty p = new VCardProperty();
      p.setName(pname);
      p.addParameter("PROP-ID", e.getKey());
      if (a.getDate() instanceof Timestamp) {
        p.setValueType(VCardValueType.TIMESTAMP);
        p.setTimestampValue(((Timestamp) a.getDate()).getUtc());
      } else if (a.getDate() instanceof PartialDate) {
        PartialDate pd = (PartialDate) a.getDate();
        if (pd.getYear() != null && pd.getMonth() != null && pd.getDay() != null) {
          p.setValueType(VCardValueType.DATE);
          p.setDateValue(LocalDate.of(pd.getYear(), pd.getMonth(), pd.getDay()));
        } else {
          p.setValueType(VCardValueType.DATE_AND_OR_TIME);
          DateAndOrTime t = DateAndOrTime.ofDate(pd.getYear(), pd.getMonth(), pd.getDay());
          p.setDateAndOrTime(t);
        }
      }
      v.addProperty(p);
    }
  }

  /**
   * Choose the JSContact Id for a converted property (RFC 9555 §2.1.2,
   * §2.3.18).
   * <p>
   * PROP-ID is used when present. Otherwise {@link IdUtility#nextId()}
   * supplies a valid RFC 9553 Id (non-empty, no {@code /}).
   *
   * @param p source property; never {@code null}
   * @return PROP-ID parameter value, or a generated Id; never {@code null}
   */
  private static String idOf(VCardProperty p) {
    String id = p.parameter("PROP-ID");
    return id != null ? id : IdUtility.nextId();
  }

  /**
   * Collect all TYPE parameter values from a property (RFC 9555 §2.3.22).
   * <p>
   * Multiple TYPE parameters and multi-valued TYPE are flattened into one
   * list, preserving order.
   *
   * @param p source property; never {@code null}
   * @return TYPE values; never {@code null}, possibly empty
   */
  private static List<String> typesOf(VCardProperty p) {
    List<String> types = new ArrayList<>();
    for (VCardParameter param : p.getParameters()) {
      if (param.getName() != null && "TYPE".equalsIgnoreCase(param.getName())) {
        types.addAll(param.getValues());
      }
    }
    return types;
  }

  /**
   * Apply PREF and context TYPE parameters to a JSContact object (RFC 9555
   * §2.3.17, §2.3.22).
   * <p>
   * PREF parses as an integer and is ignored when non-numeric. TYPE
   * {@code home} becomes context {@code private}; {@code work} and
   * {@code private} are stored as-is. Other TYPE values are not contexts.
   *
   * @param pref     setter for the JSContact {@code pref} member; never
   *                 {@code null}
   * @param contexts destination contexts map; never {@code null}, mutated in
   *                 place
   * @param p        source vCard property; never {@code null}
   */
  private static void applyPrefContexts(java.util.function.Consumer<Integer> pref,
      Map<String, Boolean> contexts, VCardProperty p) {
    String pr = p.parameter("PREF");
    if (pr != null) {
      try {
        pref.accept(Integer.valueOf(pr));
      } catch (NumberFormatException ignored) {
        // leave unset
      }
    }
    for (String t : typesOf(p)) {
      String ctx = t.toLowerCase(Locale.ROOT);
      if ("home".equals(ctx)) {
        ctx = "private";
      }
      if ("work".equals(ctx) || "private".equals(ctx)) {
        contexts.put(ctx, Boolean.TRUE);
      }
    }
  }

  /**
   * Write {@code pref} as PREF and contexts as TYPE (RFC 9555 §2.3.17,
   * §2.3.22, reverse).
   * <p>
   * Context {@code private} is written as TYPE=home. Other context keys are
   * written unchanged.
   *
   * @param p        destination vCard property; never {@code null}
   * @param pref     preference 1–100, or {@code null} to omit PREF
   * @param contexts JSContact contexts; {@code null} skips TYPE
   */
  private static void writePrefContexts(VCardProperty p, Integer pref, Map<String, Boolean> contexts) {
    if (pref != null) {
      p.addParameter("PREF", String.valueOf(pref));
    }
    if (contexts == null) {
      return;
    }
    for (String c : contexts.keySet()) {
      String t = "private".equals(c) ? "home" : c;
      p.addParameter("TYPE", t);
    }
  }

  /**
   * Copy unmapped vCard parameters onto {@code vCardParams} (RFC 9555
   * §2.15.2).
   * <p>
   * TYPE, PREF, VALUE, PROP-ID, PID, and ALTID are skipped because they have
   * dedicated conversions (RFC 9555 §§2.3.16–2.3.18, §2.3.22, §2.3.25,
   * §2.3.1). A single-valued parameter is stored as a string; a multi-valued
   * parameter is stored as a {@link List}. Names are lowercased to match the
   * jCard parameter object (RFC 7095 §3.4).
   *
   * @param target destination {@code vCardParams} map; never {@code null},
   *               mutated in place
   * @param p      source property; never {@code null}
   */
  private static void copyUnknownParams(Map<String, Object> target, VCardProperty p) {
    for (VCardParameter param : p.getParameters()) {
      String n = param.getName();
      if (n == null) {
        continue;
      }
      String u = n.toUpperCase(Locale.ROOT);
      if ("TYPE".equals(u) || "PREF".equals(u) || "VALUE".equals(u) || "PROP-ID".equals(u)
          || "PID".equals(u) || "ALTID".equals(u)) {
        continue;
      }
      if (param.getValues().size() == 1) {
        target.put(n.toLowerCase(Locale.ROOT), param.firstValue());
      } else {
        target.put(n.toLowerCase(Locale.ROOT), new ArrayList<>(param.getValues()));
      }
    }
  }

  /**
   * Read a TIMESTAMP as {@link Instant} (RFC 9555 §2.2.2).
   * <p>
   * Prefers {@link VCardProperty#getTimestampValue()}. Otherwise parses
   * {@link VCardProperty#textValue()} as ISO-8601; parse failure yields
   * {@code null}.
   *
   * @param p CREATED, REV, or other TIMESTAMP property; never {@code null}
   * @return the instant, or {@code null} when absent or unparsable
   */
  private static Instant timestampOf(VCardProperty p) {
    if (p.getTimestampValue() != null) {
      return p.getTimestampValue();
    }
    if (p.textValue() != null) {
      try {
        return Instant.parse(p.textValue());
      } catch (Exception e) {
        return null;
      }
    }
    return null;
  }

  /**
   * Encode a vCard property as a {@link JCardProp} for {@code vCardProps}
   * (RFC 9555 §2.15.1; jCard array in RFC 7095 §3.3).
   * <p>
   * The group becomes a {@code group} parameter (RFC 7095 §3.3.1.2).
   * Parameters keep lowercase names. Structured values are stored as nested
   * lists; otherwise the text value is used. A missing value type is
   * {@code unknown} (RFC 7095 §3.4.1).
   *
   * @param p source property; never {@code null}
   * @return a JCardProp; never {@code null}. Name is lowercase, empty string
   *         if the source name is {@code null}
   */
  private static JCardProp toJCardProp(VCardProperty p) {
    Map<String, Object> params = new LinkedHashMap<>();
    if (p.getGroup() != null) {
      params.put("group", p.getGroup());
    }
    for (VCardParameter param : p.getParameters()) {
      if (param.getName() == null) {
        continue;
      }
      if (param.getValues().size() == 1) {
        params.put(param.getName().toLowerCase(Locale.ROOT), param.firstValue());
      } else {
        params.put(param.getName().toLowerCase(Locale.ROOT), new ArrayList<>(param.getValues()));
      }
    }
    String type = p.getValueType() == null ? "unknown" : p.getValueType();
    Object value = p.textValue();
    if (p.getStructuredValues() != null && !p.getStructuredValues().isEmpty()) {
      value = p.getStructuredValues();
    }
    return new JCardProp(p.getName() == null ? "" : p.getName().toLowerCase(Locale.ROOT),
        params, type, value);
  }

  /**
   * Reconstruct a {@link VCardProperty} from a {@code vCardProps}
   * {@link JCardProp} (RFC 9555 §2.15.1 reverse; RFC 7095 §3.3 / §4).
   * <p>
   * The {@code group} parameter becomes the property group, not a vCard
   * parameter (RFC 7095 §3.3.1.2). Other parameters and text values are
   * copied onto the AST. This is the reverse of {@link #toJCardProp}, not
   * JSPROP (RFC 9555 §3.2.1).
   *
   * @param jp source jCard property from {@code vCardProps}; never {@code null}
   * @return a VCardProperty; never {@code null}
   */
  private static VCardProperty fromJCardProp(JCardProp jp) {
    VCardProperty p = new VCardProperty();
    p.setName(jp.getName());
    if (jp.getParameters() != null && jp.getParameters().get("group") != null) {
      p.setGroup(String.valueOf(jp.getParameters().get("group")));
    }
    if (jp.getParameters() != null) {
      for (Map.Entry<String, Object> e : jp.getParameters().entrySet()) {
        if ("group".equalsIgnoreCase(e.getKey())) {
          continue;
        }
        VCardParameter param = new VCardParameter();
        param.setName(e.getKey());
        if (e.getValue() instanceof List) {
          for (Object v : (List<?>) e.getValue()) {
            param.addValue(String.valueOf(v));
          }
        } else if (e.getValue() != null) {
          param.addValue(String.valueOf(e.getValue()));
        }
        p.addParameter(param);
      }
    }
    p.setValueType(jp.getValueType());
    for (Object v : jp.getValues()) {
      if (v != null) {
        p.getTextValues().add(String.valueOf(v));
      }
    }
    return p;
  }

  /**
   * Map a JSContact NameComponent kind to an N structured-value index (RFC
   * 9555 §2.5.5 Table 1).
   *
   * @param kind RFC 9553 kind token, or {@code null}
   * @return index in {@code 0..6}, or {@code -1} when {@code kind} is unknown
   *         or {@code null}
   */
  private static int nIndex(String kind) {
    if (kind == null) {
      return -1;
    }
    switch (kind) {
      case "surname":
        return 0;
      case "given":
        return 1;
      case "given2":
        return 2;
      case "title":
        return 3;
      case "credential":
        return 4;
      case "surname2":
        return 5;
      case "generation":
        return 6;
      default:
        return -1;
    }
  }

  /**
   * Map a JSContact AddressComponent kind to an ADR structured-value index
   * (RFC 9555 §2.6.1 Table 2; RFC 9554 18-component ADR).
   * <p>
   * {@code apartment} maps to index 8 (RFC 9554 apartment), not the RFC 6350
   * extended-address slot. {@code name} maps to index 11 (RFC 9554 street
   * name), not the RFC 6350 street-address slot. Unknown kinds return
   * {@code -1}.
   *
   * @param kind RFC 9553 kind token, or {@code null}
   * @return index in {@code 0..17}, or {@code -1} when {@code kind} is unknown
   *         or {@code null}
   */
  private static int adrIndex(String kind) {
    if (kind == null) {
      return -1;
    }
    switch (kind) {
      case "postOfficeBox":
        return 0;
      case "apartment":
        return 8;
      case "locality":
        return 3;
      case "region":
        return 4;
      case "postcode":
        return 5;
      case "country":
        return 6;
      case "room":
        return 7;
      case "floor":
        return 9;
      case "number":
        return 10;
      case "name":
        return 11;
      case "building":
        return 12;
      case "block":
        return 13;
      case "subdistrict":
        return 14;
      case "district":
        return 15;
      case "landmark":
        return 16;
      case "direction":
        return 17;
      default:
        return -1;
    }
  }

  /**
   * Allocate an empty structured value with {@code n} components, each an
   * empty list.
   * <p>
   * Used for N (7 components, RFC 9554) and ADR (18 components, RFC 9554).
   * Empty slots must still be present so the jCard/vCard structured array
   * keeps positional meaning (RFC 7095 §3.3.1.3).
   *
   * @param n component count; must be {@code >= 0}
   * @return a mutable list of {@code n} mutable empty lists; never {@code null}
   */
  private static List<List<String>> emptyStructured(int n) {
    List<List<String>> s = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      s.add(new ArrayList<>());
    }
    return s;
  }

  /**
   * Canonical seed for a missing UID: property group, name, and text value in
   * document order (RFC 9555 §2.1.1).
   * <p>
   * The same vCard therefore yields the same generated uid.
   * {@link IdUtility#uidFromSeed(String)} hashes this string as UUIDv5; this
   * method does not hash. BEGIN/END/VERSION lines that happen to be on the AST
   * are included if present.
   *
   * @param vCard source AST; never {@code null}. Callers must not pass
   *              {@code null}
   * @return a newline-separated canonical walk; never {@code null}, possibly
   *         empty
   */
  static String canonicalSeed(VCard vCard) {
    StringBuilder sb = new StringBuilder();
    for (VCardProperty p : vCard.getProperties()) {
      sb.append(p.getGroup() == null ? "" : p.getGroup()).append('|');
      sb.append(p.nameUpper()).append('|');
      sb.append(p.textValue() == null ? "" : p.textValue()).append('\n');
    }
    return sb.toString();
  }
}
