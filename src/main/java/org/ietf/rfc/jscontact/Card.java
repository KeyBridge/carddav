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
package org.ietf.rfc.jscontact;

import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.json.bind.annotation.JsonbTypeAdapter;
import org.ietf.rfc.jscontact.util.JsonbJCardPropListAdapter;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import org.ietf.rfc.jscontact.type.Kind;
import org.ietf.rfc.jscontact.util.IdUtility;
import org.ietf.rfc.jscontact.util.JsonbLocaleAdapter;
import org.ietf.rfc.jscontact.util.JsonbUtcDateTimeAdapter;

/**
 * RFC 9553 Card — canonical in-memory contact.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Card extends AbstractJsContactObject {

  public static final String VERSION_1_0 = "1.0";

  private String version = VERSION_1_0;
  @JsonbTypeAdapter(JsonbUtcDateTimeAdapter.class)
  private Instant created;
  private String kind = Kind.INDIVIDUAL;
  @JsonbTypeAdapter(JsonbLocaleAdapter.class)
  private Locale language;
  private Map<String, Boolean> members;
  private String prodId;
  private Map<String, Relation> relatedTo;
  private String uid;
  @JsonbTypeAdapter(JsonbUtcDateTimeAdapter.class)
  private Instant updated;
  private Name name;
  private Map<String, Nickname> nicknames;
  private Map<String, Organization> organizations;
  private SpeakToAs speakToAs;
  private Map<String, Title> titles;
  private Map<String, EmailAddress> emails;
  private Map<String, OnlineService> onlineServices;
  private Map<String, Phone> phones;
  private Map<String, LanguagePref> preferredLanguages;
  private Map<String, Calendar> calendars;
  private Map<String, SchedulingAddress> schedulingAddresses;
  private Map<String, Address> addresses;
  private Map<String, CryptoKey> cryptoKeys;
  private Map<String, Directory> directories;
  private Map<String, Link> links;
  private Map<String, Media> media;
  private Map<String, Map<String, Object>> localizations;
  private Map<String, Anniversary> anniversaries;
  private Map<String, Boolean> keywords;
  private Map<String, Note> notes;
  private Map<String, PersonalInfo> personalInfo;
  @JsonbTypeAdapter(JsonbJCardPropListAdapter.class)
  private List<JCardProp> vCardProps;

  public Card() {
    super("Card");
  }

  /**
   * Factory with required uid and version.
   *
   * @param uid Card uid
   * @return new Card
   */
  public static Card getInstance(String uid) {
    Card card = new Card();
    card.setUid(uid);
    card.setVersion(VERSION_1_0);
    return card;
  }

  public String addEmail(EmailAddress value) {
    return putNew(getEmails(), value);
  }

  public void putEmail(String id, EmailAddress value) {
    getEmails().put(id, value);
  }

  public EmailAddress removeEmail(String id) {
    return getEmails().remove(id);
  }

  @JsonbTransient
  public Collection<EmailAddress> emailValues() {
    return getEmails().values();
  }

  @JsonbTransient
  public EmailAddress primaryEmail() {
    return primary(getEmails(), EmailAddress::getPref);
  }

  public String addPhone(Phone value) {
    return putNew(getPhones(), value);
  }

  public void putPhone(String id, Phone value) {
    getPhones().put(id, value);
  }

  public Phone removePhone(String id) {
    return getPhones().remove(id);
  }

  @JsonbTransient
  public Collection<Phone> phoneValues() {
    return getPhones().values();
  }

  @JsonbTransient
  public Phone primaryPhone() {
    return primary(getPhones(), Phone::getPref);
  }

  public String addAddress(Address value) {
    return putNew(getAddresses(), value);
  }

  public void putAddress(String id, Address value) {
    getAddresses().put(id, value);
  }

  public Address removeAddress(String id) {
    return getAddresses().remove(id);
  }

  @JsonbTransient
  public Collection<Address> addressValues() {
    return getAddresses().values();
  }

  @JsonbTransient
  public Address primaryAddress() {
    return primary(getAddresses(), Address::getPref);
  }

  public String addNickname(Nickname value) {
    return putNew(getNicknames(), value);
  }

  public void putNickname(String id, Nickname value) {
    getNicknames().put(id, value);
  }

  public String addOrganization(Organization value) {
    return putNew(getOrganizations(), value);
  }

  public void putOrganization(String id, Organization value) {
    getOrganizations().put(id, value);
  }

  public String addTitle(Title value) {
    return putNew(getTitles(), value);
  }

  public void putTitle(String id, Title value) {
    getTitles().put(id, value);
  }

  public String addOnlineService(OnlineService value) {
    return putNew(getOnlineServices(), value);
  }

  public void putOnlineService(String id, OnlineService value) {
    getOnlineServices().put(id, value);
  }

  public String addNote(Note value) {
    return putNew(getNotes(), value);
  }

  public void putNote(String id, Note value) {
    getNotes().put(id, value);
  }

  public String addAnniversary(Anniversary value) {
    return putNew(getAnniversaries(), value);
  }

  public void putAnniversary(String id, Anniversary value) {
    getAnniversaries().put(id, value);
  }

  public String addMedia(Media value) {
    return putNew(getMedia(), value);
  }

  public void putMedia(String id, Media value) {
    getMedia().put(id, value);
  }

  public String addLink(Link value) {
    return putNew(getLinks(), value);
  }

  public void putLink(String id, Link value) {
    getLinks().put(id, value);
  }

  public String addCalendar(Calendar value) {
    return putNew(getCalendars(), value);
  }

  public void putCalendar(String id, Calendar value) {
    getCalendars().put(id, value);
  }

  public String addCryptoKey(CryptoKey value) {
    return putNew(getCryptoKeys(), value);
  }

  public void putCryptoKey(String id, CryptoKey value) {
    getCryptoKeys().put(id, value);
  }

  public String addDirectory(Directory value) {
    return putNew(getDirectories(), value);
  }

  public void putDirectory(String id, Directory value) {
    getDirectories().put(id, value);
  }

  public String addSchedulingAddress(SchedulingAddress value) {
    return putNew(getSchedulingAddresses(), value);
  }

  public void putSchedulingAddress(String id, SchedulingAddress value) {
    getSchedulingAddresses().put(id, value);
  }

  public String addLanguagePref(LanguagePref value) {
    return putNew(getPreferredLanguages(), value);
  }

  public void putLanguagePref(String id, LanguagePref value) {
    getPreferredLanguages().put(id, value);
  }

  public String addPersonalInfo(PersonalInfo value) {
    return putNew(getPersonalInfo(), value);
  }

  public void putPersonalInfo(String id, PersonalInfo value) {
    getPersonalInfo().put(id, value);
  }

  public void addKeyword(String keyword) {
    getKeywords().put(keyword, Boolean.TRUE);
  }

  public void addMember(String memberUid) {
    getMembers().put(memberUid, Boolean.TRUE);
  }

  public void putRelatedTo(String relatedUid, Relation relation) {
    getRelatedTo().put(relatedUid, relation);
  }

  public void addVCardProp(JCardProp prop) {
    getVCardProps().add(prop);
  }

  /**
   * Display name: Name.full or joined components, else uid.
   *
   * @return display string
   */
  @JsonbTransient
  public String displayName() {
    if (name != null) {
      String d = name.displayName();
      if (d != null && !d.isEmpty()) {
        return d;
      }
    }
    return uid;
  }

  private static <T> String putNew(Map<String, T> map, T value) {
    String id = IdUtility.nextId();
    map.put(id, value);
    return id;
  }

  private static <T> T primary(Map<String, T> map, Function<T, Integer> pref) {
    T best = null;
    int bestPref = Integer.MAX_VALUE;
    for (T value : map.values()) {
      Integer p = pref.apply(value);
      int n = p == null ? Integer.MAX_VALUE : p;
      if (best == null || n < bestPref) {
        best = value;
        bestPref = n;
      }
    }
    return best;
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getVersion() {
    return version;
  }

  public void setVersion(String version) {
    this.version = version;
  }

  public Instant getCreated() {
    return created;
  }

  public void setCreated(Instant created) {
    this.created = created;
  }

  public String getKind() {
    return kind;
  }

  public void setKind(String kind) {
    this.kind = kind;
  }

  public Locale getLanguage() {
    return language;
  }

  public void setLanguage(Locale language) {
    this.language = language;
  }

  public Map<String, Boolean> getMembers() {
    if (members == null) {
      members = new LinkedHashMap<>();
    }
    return members;
  }

  public void setMembers(Map<String, Boolean> members) {
    this.members = members;
  }

  public String getProdId() {
    return prodId;
  }

  public void setProdId(String prodId) {
    this.prodId = prodId;
  }

  public Map<String, Relation> getRelatedTo() {
    if (relatedTo == null) {
      relatedTo = new LinkedHashMap<>();
    }
    return relatedTo;
  }

  public void setRelatedTo(Map<String, Relation> relatedTo) {
    this.relatedTo = relatedTo;
  }

  public String getUid() {
    return uid;
  }

  public void setUid(String uid) {
    this.uid = uid;
  }

  public Instant getUpdated() {
    return updated;
  }

  public void setUpdated(Instant updated) {
    this.updated = updated;
  }

  public Name getName() {
    return name;
  }

  public void setName(Name name) {
    this.name = name;
  }

  public Map<String, Nickname> getNicknames() {
    if (nicknames == null) {
      nicknames = new LinkedHashMap<>();
    }
    return nicknames;
  }

  public void setNicknames(Map<String, Nickname> nicknames) {
    this.nicknames = nicknames;
  }

  public Map<String, Organization> getOrganizations() {
    if (organizations == null) {
      organizations = new LinkedHashMap<>();
    }
    return organizations;
  }

  public void setOrganizations(Map<String, Organization> organizations) {
    this.organizations = organizations;
  }

  public SpeakToAs getSpeakToAs() {
    return speakToAs;
  }

  public void setSpeakToAs(SpeakToAs speakToAs) {
    this.speakToAs = speakToAs;
  }

  public Map<String, Title> getTitles() {
    if (titles == null) {
      titles = new LinkedHashMap<>();
    }
    return titles;
  }

  public void setTitles(Map<String, Title> titles) {
    this.titles = titles;
  }

  public Map<String, EmailAddress> getEmails() {
    if (emails == null) {
      emails = new LinkedHashMap<>();
    }
    return emails;
  }

  public void setEmails(Map<String, EmailAddress> emails) {
    this.emails = emails;
  }

  public Map<String, OnlineService> getOnlineServices() {
    if (onlineServices == null) {
      onlineServices = new LinkedHashMap<>();
    }
    return onlineServices;
  }

  public void setOnlineServices(Map<String, OnlineService> onlineServices) {
    this.onlineServices = onlineServices;
  }

  public Map<String, Phone> getPhones() {
    if (phones == null) {
      phones = new LinkedHashMap<>();
    }
    return phones;
  }

  public void setPhones(Map<String, Phone> phones) {
    this.phones = phones;
  }

  public Map<String, LanguagePref> getPreferredLanguages() {
    if (preferredLanguages == null) {
      preferredLanguages = new LinkedHashMap<>();
    }
    return preferredLanguages;
  }

  public void setPreferredLanguages(Map<String, LanguagePref> preferredLanguages) {
    this.preferredLanguages = preferredLanguages;
  }

  public Map<String, Calendar> getCalendars() {
    if (calendars == null) {
      calendars = new LinkedHashMap<>();
    }
    return calendars;
  }

  public void setCalendars(Map<String, Calendar> calendars) {
    this.calendars = calendars;
  }

  public Map<String, SchedulingAddress> getSchedulingAddresses() {
    if (schedulingAddresses == null) {
      schedulingAddresses = new LinkedHashMap<>();
    }
    return schedulingAddresses;
  }

  public void setSchedulingAddresses(Map<String, SchedulingAddress> schedulingAddresses) {
    this.schedulingAddresses = schedulingAddresses;
  }

  public Map<String, Address> getAddresses() {
    if (addresses == null) {
      addresses = new LinkedHashMap<>();
    }
    return addresses;
  }

  public void setAddresses(Map<String, Address> addresses) {
    this.addresses = addresses;
  }

  public Map<String, CryptoKey> getCryptoKeys() {
    if (cryptoKeys == null) {
      cryptoKeys = new LinkedHashMap<>();
    }
    return cryptoKeys;
  }

  public void setCryptoKeys(Map<String, CryptoKey> cryptoKeys) {
    this.cryptoKeys = cryptoKeys;
  }

  public Map<String, Directory> getDirectories() {
    if (directories == null) {
      directories = new LinkedHashMap<>();
    }
    return directories;
  }

  public void setDirectories(Map<String, Directory> directories) {
    this.directories = directories;
  }

  public Map<String, Link> getLinks() {
    if (links == null) {
      links = new LinkedHashMap<>();
    }
    return links;
  }

  public void setLinks(Map<String, Link> links) {
    this.links = links;
  }

  public Map<String, Media> getMedia() {
    if (media == null) {
      media = new LinkedHashMap<>();
    }
    return media;
  }

  public void setMedia(Map<String, Media> media) {
    this.media = media;
  }

  public Map<String, Map<String, Object>> getLocalizations() {
    if (localizations == null) {
      localizations = new LinkedHashMap<>();
    }
    return localizations;
  }

  public void setLocalizations(Map<String, Map<String, Object>> localizations) {
    this.localizations = localizations;
  }

  public Map<String, Anniversary> getAnniversaries() {
    if (anniversaries == null) {
      anniversaries = new LinkedHashMap<>();
    }
    return anniversaries;
  }

  public void setAnniversaries(Map<String, Anniversary> anniversaries) {
    this.anniversaries = anniversaries;
  }

  public Map<String, Boolean> getKeywords() {
    if (keywords == null) {
      keywords = new LinkedHashMap<>();
    }
    return keywords;
  }

  public void setKeywords(Map<String, Boolean> keywords) {
    this.keywords = keywords;
  }

  public Map<String, Note> getNotes() {
    if (notes == null) {
      notes = new LinkedHashMap<>();
    }
    return notes;
  }

  public void setNotes(Map<String, Note> notes) {
    this.notes = notes;
  }

  public Map<String, PersonalInfo> getPersonalInfo() {
    if (personalInfo == null) {
      personalInfo = new LinkedHashMap<>();
    }
    return personalInfo;
  }

  public void setPersonalInfo(Map<String, PersonalInfo> personalInfo) {
    this.personalInfo = personalInfo;
  }

  @JsonbProperty("vCardProps")
  @JsonbTypeAdapter(JsonbJCardPropListAdapter.class)
  public List<JCardProp> getVCardProps() {
    if (vCardProps == null) {
      vCardProps = new ArrayList<>();
    }
    return vCardProps;
  }

  // Yasson read-name is the setter; JavaBeans keeps VCardProps for getVCard*
  @JsonbProperty("vCardProps")
  @JsonbTypeAdapter(JsonbJCardPropListAdapter.class)
  public void setVCardProps(List<JCardProp> vCardProps) {
    this.vCardProps = vCardProps;
  }
  //</editor-fold>

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    if (!super.equals(obj)) {
      return false;
    }
    Card other = (Card) obj;
    return Objects.equals(version, other.version)
        && Objects.equals(created, other.created)
        && Objects.equals(kind, other.kind)
        && Objects.equals(language, other.language)
        && Objects.equals(members, other.members)
        && Objects.equals(prodId, other.prodId)
        && Objects.equals(relatedTo, other.relatedTo)
        && Objects.equals(uid, other.uid)
        && Objects.equals(updated, other.updated)
        && Objects.equals(name, other.name)
        && Objects.equals(nicknames, other.nicknames)
        && Objects.equals(organizations, other.organizations)
        && Objects.equals(speakToAs, other.speakToAs)
        && Objects.equals(titles, other.titles)
        && Objects.equals(emails, other.emails)
        && Objects.equals(onlineServices, other.onlineServices)
        && Objects.equals(phones, other.phones)
        && Objects.equals(preferredLanguages, other.preferredLanguages)
        && Objects.equals(calendars, other.calendars)
        && Objects.equals(schedulingAddresses, other.schedulingAddresses)
        && Objects.equals(addresses, other.addresses)
        && Objects.equals(cryptoKeys, other.cryptoKeys)
        && Objects.equals(directories, other.directories)
        && Objects.equals(links, other.links)
        && Objects.equals(media, other.media)
        && Objects.equals(localizations, other.localizations)
        && Objects.equals(anniversaries, other.anniversaries)
        && Objects.equals(keywords, other.keywords)
        && Objects.equals(notes, other.notes)
        && Objects.equals(personalInfo, other.personalInfo)
        && Objects.equals(vCardProps, other.vCardProps);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), version, created, kind, language, members, prodId,
        relatedTo, uid, updated, name, nicknames, organizations, speakToAs, titles, emails,
        onlineServices, phones, preferredLanguages, calendars, schedulingAddresses, addresses,
        cryptoKeys, directories, links, media, localizations, anniversaries, keywords, notes,
        personalInfo, vCardProps);
  }
}
