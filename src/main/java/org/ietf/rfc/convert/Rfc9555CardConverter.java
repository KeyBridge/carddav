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
 * RFC 9555 CardConverter. Methods group by RFC section.
 * <p>
 * Generated uid is UUIDv5 of a canonical property walk (name, group, value),
 * not {@code UUID.randomUUID()}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Rfc9555CardConverter implements CardConverter {

  public static CardConverter getInstance() {
    return new Rfc9555CardConverter();
  }

  @Override
  public Card toJsContact(VCard vCard) {
    Card card = new Card();
    if (vCard == null) {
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
        card.addVCardProp(toJCardProp(p));
        break;
    }
  }

  private void convertFn(Card card, VCardProperty p) {
    if (card.getName() == null) {
      card.setName(new Name());
    }
    if (card.getName().getFull() == null) {
      card.getName().setFull(p.textValue());
    } else {
      card.addVCardProp(toJCardProp(p));
    }
  }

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

  private void convertEmail(Card card, VCardProperty p) {
    EmailAddress e = new EmailAddress();
    e.setAddress(p.textValue());
    applyPrefContexts(e::setPref, e.getContexts(), p);
    copyUnknownParams(e.getVCardParams(), p);
    card.putEmail(idOf(p), e);
  }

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

  private void convertTitle(Card card, VCardProperty p) {
    Title t = new Title();
    t.setName(p.textValue());
    t.setKind("ROLE".equals(p.nameUpper()) ? "role" : "title");
    t.setVCardName(p.getName());
    card.putTitle(idOf(p), t);
  }

  private void convertNickname(Card card, VCardProperty p) {
    for (String n : p.getTextValues()) {
      Nickname nick = new Nickname();
      nick.setName(n);
      applyPrefContexts(nick::setPref, nick.getContexts(), p);
      card.addNickname(nick);
    }
  }

  private void convertNote(Card card, VCardProperty p) {
    Note n = new Note();
    n.setNote(p.textValue());
    card.putNote(idOf(p), n);
  }

  private void convertPhoto(Card card, VCardProperty p) {
    Media m = new Media();
    m.setKind("photo");
    m.setUri(p.textValue());
    card.putMedia(idOf(p), m);
  }

  private void convertUrl(Card card, VCardProperty p) {
    Link link = new Link();
    link.setUri(p.textValue());
    card.putLink(idOf(p), link);
  }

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

  private void convertRelated(Card card, VCardProperty p) {
    Relation r = new Relation();
    for (String t : typesOf(p)) {
      r.getRelation().put(t.toLowerCase(Locale.ROOT), Boolean.TRUE);
    }
    String key = p.textValue() != null ? p.textValue() : idOf(p);
    card.putRelatedTo(key, r);
  }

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

  private void writeEmails(VCard v, Card card) {
    for (Map.Entry<String, EmailAddress> e : card.getEmails().entrySet()) {
      EmailAddress a = e.getValue();
      VCardProperty p = new VCardProperty("EMAIL", a.getAddress());
      p.addParameter("PROP-ID", e.getKey());
      writePrefContexts(p, a.getPref(), a.getContexts());
      v.addProperty(p);
    }
  }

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

  private void writeTitles(VCard v, Card card) {
    for (Map.Entry<String, Title> e : card.getTitles().entrySet()) {
      Title t = e.getValue();
      String pname = "role".equalsIgnoreCase(t.getKind()) ? "ROLE" : "TITLE";
      VCardProperty p = new VCardProperty(pname, t.getName());
      p.addParameter("PROP-ID", e.getKey());
      v.addProperty(p);
    }
  }

  private void writeNicknames(VCard v, Card card) {
    for (Map.Entry<String, Nickname> e : card.getNicknames().entrySet()) {
      VCardProperty p = new VCardProperty("NICKNAME", e.getValue().getName());
      p.addParameter("PROP-ID", e.getKey());
      v.addProperty(p);
    }
  }

  private void writeNotes(VCard v, Card card) {
    for (Map.Entry<String, Note> e : card.getNotes().entrySet()) {
      VCardProperty p = new VCardProperty("NOTE", e.getValue().getNote());
      p.addParameter("PROP-ID", e.getKey());
      v.addProperty(p);
    }
  }

  private void writeKeywords(VCard v, Card card) {
    if (card.getKeywords().isEmpty()) {
      return;
    }
    VCardProperty p = new VCardProperty();
    p.setName("CATEGORIES");
    p.setTextValues(new ArrayList<>(card.getKeywords().keySet()));
    v.addProperty(p);
  }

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

  private static String idOf(VCardProperty p) {
    String id = p.parameter("PROP-ID");
    return id != null ? id : IdUtility.nextId();
  }

  private static List<String> typesOf(VCardProperty p) {
    List<String> types = new ArrayList<>();
    for (VCardParameter param : p.getParameters()) {
      if (param.getName() != null && "TYPE".equalsIgnoreCase(param.getName())) {
        types.addAll(param.getValues());
      }
    }
    return types;
  }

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

  private static List<List<String>> emptyStructured(int n) {
    List<List<String>> s = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      s.add(new ArrayList<>());
    }
    return s;
  }

  /**
   * Canonical seed for a missing UID: property names and values in order.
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
