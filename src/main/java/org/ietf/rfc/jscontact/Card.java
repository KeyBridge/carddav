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
 * JSContact Card: contact information of a person, organization, or company
 * (RFC 9553 Section 2).
 * <p>
 * Top-level object; {@code @type} MUST be {@code "Card"} (Section 2.1.1).
 * {@code version} (Section 2.1.2) and {@code uid} (Section 2.1.9) are
 * mandatory on the wire. Media type is defined in RFC 9553 Section 3.1.
 * <p>
 * Multi-valued RFC properties are {@code Map<String, T>} keyed by RFC 9553
 * Section 1.4.1 {@code Id}. Map getters allocate an empty
 * {@link LinkedHashMap} if null and never return null. {@code vCardProps}
 * is a list; its getter allocates an empty {@link ArrayList} if null.
 * {@code add*}, {@code put*}, {@code remove*}, {@code primary*}, and value
 * iterators are Java helpers, not wire fields ({@code @JsonbTransient} where
 * present).
 * <p>
 * {@code UTCDateTime} fields ({@code created}, {@code updated}) are
 * {@link Instant} (Section 1.4.5). {@code language} is {@link Locale}
 * (Section 2.1.5). {@code pref} on nested objects is UnsignedInt 1–100,
 * lower more preferred (Section 1.5.3). {@code localizations} is
 * {@code String[PatchObject]} (Section 2.7.1 / Section 1.4.3).
 * {@code vCardProps} is RFC 9555 Section 2.15.1.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Card extends AbstractJsContactObject {

  /**
   * IANA-registered JSContact version {@code "1.0"} (RFC 9553 Section 1.9.2
   * and Section 2.1.2).
   */
  public static final String VERSION_1_0 = "1.0";

  /**
   * JSContact version of this Card (RFC 9553 Section 2.1.2). Mandatory on the
   * wire. MUST be an IANA-registered JSContact Version value. Default
   * {@link #VERSION_1_0}.
   */
  private String version = VERSION_1_0;
  /**
   * Date and time when the Card was created (RFC 9553 Section 2.1.3).
   * Optional. Section 1.4.5 UTCDateTime stored as {@link Instant}.
   */
  @JsonbTypeAdapter(JsonbUtcDateTimeAdapter.class)
  private Instant created;
  /**
   * Kind of entity the Card represents (RFC 9553 Section 2.1.4). Optional;
   * default {@code individual}. Enumerated: {@code individual}, {@code group},
   * {@code org}, {@code location}, {@code device}, {@code application}.
   */
  private String kind = Kind.INDIVIDUAL;
  /**
   * Language tag that best describes text in the Card (RFC 9553 Section
   * 2.1.5, RFC 5646). Optional. Stored as {@link Locale}.
   */
  @JsonbTypeAdapter(JsonbLocaleAdapter.class)
  private Locale language;
  /**
   * Members of a group Card (RFC 9553 Section 2.1.6). Optional.
   * {@code String[Boolean]} keyed by member {@code uid}; each boolean MUST be
   * {@code true}. If set, {@link #kind} MUST be {@code group}.
   */
  private Map<String, Boolean> members;
  /**
   * Identifier of the product that created the Card (RFC 9553 Section 2.1.7).
   * Optional. If set, MUST be at least one character long.
   */
  private String prodId;
  /**
   * Related Cards (RFC 9553 Section 2.1.8). Optional. Keys are the related
   * Card {@code uid}; values define the {@link Relation}.
   */
  private Map<String, Relation> relatedTo;
  /**
   * Identifier that associates this object as the same across systems
   * (RFC 9553 Section 2.1.9). Mandatory. SHOULD be a URN in the UUID
   * namespace (UUID version 4 RECOMMENDED); MAY be a URI or free text for
   * vCard compatibility.
   */
  private String uid;
  /**
   * Date and time when Card data was last modified (RFC 9553 Section 2.1.10).
   * Optional. Section 1.4.5 UTCDateTime stored as {@link Instant}.
   */
  @JsonbTypeAdapter(JsonbUtcDateTimeAdapter.class)
  private Instant updated;
  /**
   * Name of the entity (RFC 9553 Section 2.2.1). Optional. Any type of name;
   * need not be a legal name.
   */
  private Name name;
  /**
   * Nicknames (RFC 9553 Section 2.2.2). Optional {@code Id[Nickname]}.
   */
  private Map<String, Nickname> nicknames;
  /**
   * Organizations (RFC 9553 Section 2.2.3). Optional
   * {@code Id[Organization]}.
   */
  private Map<String, Organization> organizations;
  /**
   * How to address, speak to, or refer to the entity (RFC 9553 Section
   * 2.2.4). Optional.
   */
  private SpeakToAs speakToAs;
  /**
   * Job titles or functional positions (RFC 9553 Section 2.2.5). Optional
   * {@code Id[Title]}.
   */
  private Map<String, Title> titles;
  /**
   * Email addresses (RFC 9553 Section 2.3.1). Optional
   * {@code Id[EmailAddress]}.
   */
  private Map<String, EmailAddress> emails;
  /**
   * Online services (RFC 9553 Section 2.3.2). Optional
   * {@code Id[OnlineService]}.
   */
  private Map<String, OnlineService> onlineServices;
  /**
   * Phone numbers (RFC 9553 Section 2.3.3). Optional {@code Id[Phone]}.
   */
  private Map<String, Phone> phones;
  /**
   * Preferred languages for contacting the entity (RFC 9553 Section 2.3.4).
   * Optional {@code Id[LanguagePref]}.
   */
  private Map<String, LanguagePref> preferredLanguages;
  /**
   * Calendaring resources (RFC 9553 Section 2.4.1). Optional
   * {@code Id[Calendar]}.
   */
  private Map<String, Calendar> calendars;
  /**
   * Calendar scheduling addresses (RFC 9553 Section 2.4.2). Optional
   * {@code Id[SchedulingAddress]}.
   */
  private Map<String, SchedulingAddress> schedulingAddresses;
  /**
   * Postal addresses and geographic locations (RFC 9553 Section 2.5.1).
   * Optional {@code Id[Address]}.
   */
  private Map<String, Address> addresses;
  /**
   * Cryptographic resources (RFC 9553 Section 2.6.1). Optional
   * {@code Id[CryptoKey]}.
   */
  private Map<String, CryptoKey> cryptoKeys;
  /**
   * Directories containing information about the entity (RFC 9553 Section
   * 2.6.2). Optional {@code Id[Directory]}.
   */
  private Map<String, Directory> directories;
  /**
   * Links that do not fit other resource properties (RFC 9553 Section 2.6.3).
   * Optional {@code Id[Link]}.
   */
  private Map<String, Link> links;
  /**
   * Photographs, avatars, or sounds (RFC 9553 Section 2.6.4). Optional
   * {@code Id[Media]}.
   */
  private Map<String, Media> media;
  /**
   * Localized property values (RFC 9553 Section 2.7.1). Optional
   * {@code String[PatchObject]}. Keys are RFC 5646 language tags; values are
   * Section 1.4.3 PatchObject maps (JSON Pointer path without leading
   * {@code /} to replacement or {@code null} to remove). A patch MUST NOT
   * target {@code localizations}.
   */
  private Map<String, Map<String, Object>> localizations;
  /**
   * Memorable dates and events (RFC 9553 Section 2.8.1). Optional
   * {@code Id[Anniversary]}.
   */
  private Map<String, Anniversary> anniversaries;
  /**
   * Free-text keywords / tags (RFC 9553 Section 2.8.2). Optional
   * {@code String[Boolean]}; each boolean MUST be {@code true}.
   */
  private Map<String, Boolean> keywords;
  /**
   * Free-text notes (RFC 9553 Section 2.8.3). Optional {@code Id[Note]}.
   */
  private Map<String, Note> notes;
  /**
   * Personal information (RFC 9553 Section 2.8.4). Optional
   * {@code Id[PersonalInfo]}.
   */
  private Map<String, PersonalInfo> personalInfo;
  /**
   * Unmapped vCard properties (RFC 9555 Section 2.15.1). Optional
   * {@code JCardProp[]} of RFC 7095 Section 3.3 tuples. Card only.
   */
  @JsonbTypeAdapter(JsonbJCardPropListAdapter.class)
  private List<JCardProp> vCardProps;

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Card"} (RFC 9553
   * Section 2.1.1). {@code version} defaults to {@link #VERSION_1_0};
   * {@code kind} defaults to {@code individual}.
   */
  public Card() {
    super("Card");
  }

  /**
   * Factory with required {@code uid} and version {@link #VERSION_1_0}
   * (RFC 9553 Section 2.1.9 and Section 2.1.2).
   *
   * @param uid Card uid; {@code null} is stored (invalid on the wire)
   * @return new Card with {@code @type} {@code "Card"}
   */
  public static Card getInstance(String uid) {
    Card card = new Card();
    card.setUid(uid);
    card.setVersion(VERSION_1_0);
    return card;
  }

  /**
   * Adds an email under a generated RFC 9553 Section 1.4.1 {@code Id}. Java
   * helper, not a wire field.
   *
   * @param value address to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addEmail(EmailAddress value) {
    return putNew(getEmails(), value);
  }

  /**
   * Puts an email under a caller-supplied Id. Java helper, not a wire field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; must be non-empty and must not
   *              contain {@code '/'}
   * @param value address to store; {@code null} is stored as the map value
   */
  public void putEmail(String id, EmailAddress value) {
    getEmails().put(id, value);
  }

  /**
   * Removes the email for {@code id}. Java helper, not a wire field.
   *
   * @param id map key; {@code null} is allowed by {@link Map#remove(Object)}
   * @return removed address, or {@code null} if none
   */
  public EmailAddress removeEmail(String id) {
    return getEmails().remove(id);
  }

  /**
   * Live view of email map values. Java helper, not a wire field.
   *
   * @return emails map values; never null (empty if unset)
   */
  @JsonbTransient
  public Collection<EmailAddress> emailValues() {
    return getEmails().values();
  }

  /**
   * Email with the lowest {@code pref} (RFC 9553 Section 1.5.3). Unset pref
   * is least preferred. Java helper, not a wire field.
   *
   * @return most-preferred email, first map value if all prefs are unset, or
   *         {@code null} if the map is empty
   */
  @JsonbTransient
  public EmailAddress primaryEmail() {
    return primary(getEmails(), EmailAddress::getPref);
  }

  /**
   * Adds a phone under a generated Id. Java helper, not a wire field.
   *
   * @param value phone to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addPhone(Phone value) {
    return putNew(getPhones(), value);
  }

  /**
   * Puts a phone under a caller-supplied Id. Java helper, not a wire field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value phone to store; {@code null} is stored as the map value
   */
  public void putPhone(String id, Phone value) {
    getPhones().put(id, value);
  }

  /**
   * Removes the phone for {@code id}. Java helper, not a wire field.
   *
   * @param id map key; {@code null} is allowed by {@link Map#remove(Object)}
   * @return removed phone, or {@code null} if none
   */
  public Phone removePhone(String id) {
    return getPhones().remove(id);
  }

  /**
   * Live view of phone map values. Java helper, not a wire field.
   *
   * @return phones map values; never null (empty if unset)
   */
  @JsonbTransient
  public Collection<Phone> phoneValues() {
    return getPhones().values();
  }

  /**
   * Phone with the lowest {@code pref} (RFC 9553 Section 1.5.3). Java helper,
   * not a wire field.
   *
   * @return most-preferred phone, first map value if all prefs are unset, or
   *         {@code null} if the map is empty
   */
  @JsonbTransient
  public Phone primaryPhone() {
    return primary(getPhones(), Phone::getPref);
  }

  /**
   * Adds an address under a generated Id. Java helper, not a wire field.
   *
   * @param value address to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addAddress(Address value) {
    return putNew(getAddresses(), value);
  }

  /**
   * Puts an address under a caller-supplied Id. Java helper, not a wire
   * field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value address to store; {@code null} is stored as the map value
   */
  public void putAddress(String id, Address value) {
    getAddresses().put(id, value);
  }

  /**
   * Removes the address for {@code id}. Java helper, not a wire field.
   *
   * @param id map key; {@code null} is allowed by {@link Map#remove(Object)}
   * @return removed address, or {@code null} if none
   */
  public Address removeAddress(String id) {
    return getAddresses().remove(id);
  }

  /**
   * Live view of address map values. Java helper, not a wire field.
   *
   * @return addresses map values; never null (empty if unset)
   */
  @JsonbTransient
  public Collection<Address> addressValues() {
    return getAddresses().values();
  }

  /**
   * Address with the lowest {@code pref} (RFC 9553 Section 1.5.3). Java
   * helper, not a wire field.
   *
   * @return most-preferred address, first map value if all prefs are unset,
   *         or {@code null} if the map is empty
   */
  @JsonbTransient
  public Address primaryAddress() {
    return primary(getAddresses(), Address::getPref);
  }

  /**
   * Adds a nickname under a generated Id. Java helper, not a wire field.
   *
   * @param value nickname to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addNickname(Nickname value) {
    return putNew(getNicknames(), value);
  }

  /**
   * Puts a nickname under a caller-supplied Id. Java helper, not a wire
   * field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value nickname to store; {@code null} is stored as the map value
   */
  public void putNickname(String id, Nickname value) {
    getNicknames().put(id, value);
  }

  /**
   * Adds an organization under a generated Id. Java helper, not a wire field.
   *
   * @param value organization to store; {@code null} is stored as the map
   *              value
   * @return newly allocated Id; never null
   */
  public String addOrganization(Organization value) {
    return putNew(getOrganizations(), value);
  }

  /**
   * Puts an organization under a caller-supplied Id. Java helper, not a wire
   * field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value organization to store; {@code null} is stored as the map
   *              value
   */
  public void putOrganization(String id, Organization value) {
    getOrganizations().put(id, value);
  }

  /**
   * Adds a title under a generated Id. Java helper, not a wire field.
   *
   * @param value title to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addTitle(Title value) {
    return putNew(getTitles(), value);
  }

  /**
   * Puts a title under a caller-supplied Id. Java helper, not a wire field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value title to store; {@code null} is stored as the map value
   */
  public void putTitle(String id, Title value) {
    getTitles().put(id, value);
  }

  /**
   * Adds an online service under a generated Id. Java helper, not a wire
   * field.
   *
   * @param value service to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addOnlineService(OnlineService value) {
    return putNew(getOnlineServices(), value);
  }

  /**
   * Puts an online service under a caller-supplied Id. Java helper, not a
   * wire field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value service to store; {@code null} is stored as the map value
   */
  public void putOnlineService(String id, OnlineService value) {
    getOnlineServices().put(id, value);
  }

  /**
   * Adds a note under a generated Id. Java helper, not a wire field.
   *
   * @param value note to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addNote(Note value) {
    return putNew(getNotes(), value);
  }

  /**
   * Puts a note under a caller-supplied Id. Java helper, not a wire field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value note to store; {@code null} is stored as the map value
   */
  public void putNote(String id, Note value) {
    getNotes().put(id, value);
  }

  /**
   * Adds an anniversary under a generated Id. Java helper, not a wire field.
   *
   * @param value anniversary to store; {@code null} is stored as the map
   *              value
   * @return newly allocated Id; never null
   */
  public String addAnniversary(Anniversary value) {
    return putNew(getAnniversaries(), value);
  }

  /**
   * Puts an anniversary under a caller-supplied Id. Java helper, not a wire
   * field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value anniversary to store; {@code null} is stored as the map
   *              value
   */
  public void putAnniversary(String id, Anniversary value) {
    getAnniversaries().put(id, value);
  }

  /**
   * Adds media under a generated Id. Java helper, not a wire field.
   *
   * @param value media to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addMedia(Media value) {
    return putNew(getMedia(), value);
  }

  /**
   * Puts media under a caller-supplied Id. Java helper, not a wire field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value media to store; {@code null} is stored as the map value
   */
  public void putMedia(String id, Media value) {
    getMedia().put(id, value);
  }

  /**
   * Adds a link under a generated Id. Java helper, not a wire field.
   *
   * @param value link to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addLink(Link value) {
    return putNew(getLinks(), value);
  }

  /**
   * Puts a link under a caller-supplied Id. Java helper, not a wire field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value link to store; {@code null} is stored as the map value
   */
  public void putLink(String id, Link value) {
    getLinks().put(id, value);
  }

  /**
   * Adds a calendar under a generated Id. Java helper, not a wire field.
   *
   * @param value calendar to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addCalendar(Calendar value) {
    return putNew(getCalendars(), value);
  }

  /**
   * Puts a calendar under a caller-supplied Id. Java helper, not a wire
   * field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value calendar to store; {@code null} is stored as the map value
   */
  public void putCalendar(String id, Calendar value) {
    getCalendars().put(id, value);
  }

  /**
   * Adds a crypto key under a generated Id. Java helper, not a wire field.
   *
   * @param value key to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addCryptoKey(CryptoKey value) {
    return putNew(getCryptoKeys(), value);
  }

  /**
   * Puts a crypto key under a caller-supplied Id. Java helper, not a wire
   * field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value key to store; {@code null} is stored as the map value
   */
  public void putCryptoKey(String id, CryptoKey value) {
    getCryptoKeys().put(id, value);
  }

  /**
   * Adds a directory under a generated Id. Java helper, not a wire field.
   *
   * @param value directory to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addDirectory(Directory value) {
    return putNew(getDirectories(), value);
  }

  /**
   * Puts a directory under a caller-supplied Id. Java helper, not a wire
   * field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value directory to store; {@code null} is stored as the map value
   */
  public void putDirectory(String id, Directory value) {
    getDirectories().put(id, value);
  }

  /**
   * Adds a scheduling address under a generated Id. Java helper, not a wire
   * field.
   *
   * @param value address to store; {@code null} is stored as the map value
   * @return newly allocated Id; never null
   */
  public String addSchedulingAddress(SchedulingAddress value) {
    return putNew(getSchedulingAddresses(), value);
  }

  /**
   * Puts a scheduling address under a caller-supplied Id. Java helper, not a
   * wire field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value address to store; {@code null} is stored as the map value
   */
  public void putSchedulingAddress(String id, SchedulingAddress value) {
    getSchedulingAddresses().put(id, value);
  }

  /**
   * Adds a language preference under a generated Id. Java helper, not a wire
   * field.
   *
   * @param value language preference to store; {@code null} is stored as the
   *              map value
   * @return newly allocated Id; never null
   */
  public String addLanguagePref(LanguagePref value) {
    return putNew(getPreferredLanguages(), value);
  }

  /**
   * Puts a language preference under a caller-supplied Id. Java helper, not a
   * wire field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value language preference to store; {@code null} is stored as the
   *              map value
   */
  public void putLanguagePref(String id, LanguagePref value) {
    getPreferredLanguages().put(id, value);
  }

  /**
   * Adds personal info under a generated Id. Java helper, not a wire field.
   *
   * @param value personal info to store; {@code null} is stored as the map
   *              value
   * @return newly allocated Id; never null
   */
  public String addPersonalInfo(PersonalInfo value) {
    return putNew(getPersonalInfo(), value);
  }

  /**
   * Puts personal info under a caller-supplied Id. Java helper, not a wire
   * field.
   *
   * @param id    RFC 9553 Section 1.4.1 Id; non-empty, no {@code '/'}
   * @param value personal info to store; {@code null} is stored as the map
   *              value
   */
  public void putPersonalInfo(String id, PersonalInfo value) {
    getPersonalInfo().put(id, value);
  }

  /**
   * Adds a keyword with boolean {@code true} (RFC 9553 Section 2.8.2). Java
   * helper, not a wire field.
   *
   * @param keyword tag text used as the map key; {@code null} is allowed as a
   *                key
   */
  public void addKeyword(String keyword) {
    getKeywords().put(keyword, Boolean.TRUE);
  }

  /**
   * Adds a group member {@code uid} with boolean {@code true} (RFC 9553
   * Section 2.1.6). Java helper, not a wire field.
   *
   * @param memberUid uid of the member Card; {@code null} is allowed as a key
   */
  public void addMember(String memberUid) {
    getMembers().put(memberUid, Boolean.TRUE);
  }

  /**
   * Puts a relation under the related Card {@code uid} (RFC 9553 Section
   * 2.1.8). Java helper, not a wire field.
   *
   * @param relatedUid uid of the related Card; {@code null} is allowed as a
   *                   key
   * @param relation   relation object; {@code null} is stored as the map
   *                   value
   */
  public void putRelatedTo(String relatedUid, Relation relation) {
    getRelatedTo().put(relatedUid, relation);
  }

  /**
   * Appends an unmapped vCard property (RFC 9555 Section 2.15.1). Java helper,
   * not a wire field.
   *
   * @param prop jCard property tuple; {@code null} is stored as a null list
   *             element
   */
  public void addVCardProp(JCardProp prop) {
    getVCardProps().add(prop);
  }

  /**
   * Display name: {@link Name#displayName()} if non-empty, else {@link #uid}.
   * Java helper, not a wire field.
   *
   * @return name display string, or {@code uid} (which may itself be
   *         {@code null}) when name is unset or empty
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

  /**
   * Inserts {@code value} under a generated Id (RFC 9553 Section 1.4.1).
   *
   * @param <T>   map value type
   * @param map   destination; never null (callers pass an allocating getter)
   * @param value object to store; may be null
   * @return generated Id; never null
   */
  private static <T> String putNew(Map<String, T> map, T value) {
    // generated Id; not a wire field
    String id = IdUtility.nextId();
    map.put(id, value);
    return id;
  }

  /**
   * Picks the map value with the lowest {@code pref} (RFC 9553 Section
   * 1.5.3). Null pref is {@link Integer#MAX_VALUE} (least preferred).
   *
   * @param <T>  map value type
   * @param map  values to scan; never null
   * @param pref preference accessor; never null
   * @return most-preferred value, or {@code null} if {@code map} is empty
   */
  private static <T> T primary(Map<String, T> map, Function<T, Integer> pref) {
    // lower pref wins; null pref is least preferred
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

  /**
   * Presence helpers that inspect the field without allocating an empty map
   * or list. JSON-B and persistence converters must use these instead of
   * {@code getX() != null}.
   */
  public boolean hasMembers() {
    return assigned(members);
  }

  public boolean hasRelatedTo() {
    return assigned(relatedTo);
  }

  public boolean hasName() {
    return name != null;
  }

  public boolean hasNicknames() {
    return assigned(nicknames);
  }

  public boolean hasOrganizations() {
    return assigned(organizations);
  }

  public boolean hasSpeakToAs() {
    return speakToAs != null;
  }

  public boolean hasTitles() {
    return assigned(titles);
  }

  public boolean hasEmails() {
    return assigned(emails);
  }

  public boolean hasOnlineServices() {
    return assigned(onlineServices);
  }

  public boolean hasPhones() {
    return assigned(phones);
  }

  public boolean hasPreferredLanguages() {
    return assigned(preferredLanguages);
  }

  public boolean hasCalendars() {
    return assigned(calendars);
  }

  public boolean hasSchedulingAddresses() {
    return assigned(schedulingAddresses);
  }

  public boolean hasAddresses() {
    return assigned(addresses);
  }

  public boolean hasCryptoKeys() {
    return assigned(cryptoKeys);
  }

  public boolean hasDirectories() {
    return assigned(directories);
  }

  public boolean hasLinks() {
    return assigned(links);
  }

  public boolean hasMedia() {
    return assigned(media);
  }

  public boolean hasLocalizations() {
    return assigned(localizations);
  }

  public boolean hasAnniversaries() {
    return assigned(anniversaries);
  }

  public boolean hasKeywords() {
    return assigned(keywords);
  }

  public boolean hasNotes() {
    return assigned(notes);
  }

  public boolean hasPersonalInfo() {
    return assigned(personalInfo);
  }

  public boolean hasVCardProps() {
    return assigned(vCardProps);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  /**
   * Returns the JSContact version (RFC 9553 Section 2.1.2).
   *
   * @return version string; never rewritten by this getter; default
   *         {@link #VERSION_1_0} unless cleared
   */
  public String getVersion() {
    return version;
  }

  /**
   * Replaces the JSContact version (RFC 9553 Section 2.1.2).
   *
   * @param version IANA-registered version; {@code null} clears the field
   *                (invalid on the wire)
   */
  public void setVersion(String version) {
    this.version = version;
  }

  /**
   * Returns Card creation time (RFC 9553 Section 2.1.3).
   *
   * @return UTCDateTime as {@link Instant}; {@code null} if unset
   */
  public Instant getCreated() {
    return created;
  }

  /**
   * Replaces Card creation time (RFC 9553 Section 2.1.3).
   *
   * @param created UTCDateTime; {@code null} clears the field
   */
  public void setCreated(Instant created) {
    this.created = created;
  }

  /**
   * Returns the entity kind (RFC 9553 Section 2.1.4).
   *
   * @return kind token; default {@code individual} unless cleared
   */
  public String getKind() {
    return kind;
  }

  /**
   * Replaces the entity kind (RFC 9553 Section 2.1.4).
   *
   * @param kind enumerated kind or extension; {@code null} clears the field
   */
  public void setKind(String kind) {
    this.kind = kind;
  }

  /**
   * Returns the Card language (RFC 9553 Section 2.1.5).
   *
   * @return RFC 5646 tag as {@link Locale}; {@code null} if unset
   */
  public Locale getLanguage() {
    return language;
  }

  /**
   * Replaces the Card language (RFC 9553 Section 2.1.5).
   *
   * @param language RFC 5646 tag as {@link Locale}; {@code null} clears the
   *                 field
   */
  public void setLanguage(Locale language) {
    this.language = language;
  }

  /**
   * Returns group members (RFC 9553 Section 2.1.6).
   *
   * @return mutable map of member uid to {@link Boolean#TRUE}; never null
   */
  public Map<String, Boolean> getMembers() {
    // empty not null — callers mutate
    if (members == null) {
      members = new LinkedHashMap<>();
    }
    return members;
  }

  /**
   * Replaces group members (RFC 9553 Section 2.1.6).
   *
   * @param members replacement map; {@code null} leaves the field null until
   *                the next getter allocates an empty map
   */
  public void setMembers(Map<String, Boolean> members) {
    this.members = members;
  }

  /**
   * Returns the product identifier (RFC 9553 Section 2.1.7).
   *
   * @return prodId; {@code null} if unset
   */
  public String getProdId() {
    return prodId;
  }

  /**
   * Replaces the product identifier (RFC 9553 Section 2.1.7).
   *
   * @param prodId at least one character when set; {@code null} clears the
   *               field
   */
  public void setProdId(String prodId) {
    this.prodId = prodId;
  }

  /**
   * Returns related Cards (RFC 9553 Section 2.1.8).
   *
   * @return mutable map of related uid to {@link Relation}; never null
   */
  public Map<String, Relation> getRelatedTo() {
    // empty not null — callers mutate
    if (relatedTo == null) {
      relatedTo = new LinkedHashMap<>();
    }
    return relatedTo;
  }

  /**
   * Replaces related Cards (RFC 9553 Section 2.1.8).
   *
   * @param relatedTo replacement map; {@code null} leaves the field null until
   *                  the next getter allocates an empty map
   */
  public void setRelatedTo(Map<String, Relation> relatedTo) {
    this.relatedTo = relatedTo;
  }

  /**
   * Returns the Card uid (RFC 9553 Section 2.1.9).
   *
   * @return uid; {@code null} if not yet set (invalid on the wire)
   */
  public String getUid() {
    return uid;
  }

  /**
   * Replaces the Card uid (RFC 9553 Section 2.1.9).
   *
   * @param uid URN, URI, or free text; {@code null} clears the field (invalid
   *            on the wire)
   */
  public void setUid(String uid) {
    this.uid = uid;
  }

  /**
   * Returns last-modified time (RFC 9553 Section 2.1.10).
   *
   * @return UTCDateTime as {@link Instant}; {@code null} if unset
   */
  public Instant getUpdated() {
    return updated;
  }

  /**
   * Replaces last-modified time (RFC 9553 Section 2.1.10).
   *
   * @param updated UTCDateTime; {@code null} clears the field
   */
  public void setUpdated(Instant updated) {
    this.updated = updated;
  }

  /**
   * Returns the entity name (RFC 9553 Section 2.2.1).
   *
   * @return name object; {@code null} if unset
   */
  public Name getName() {
    return name;
  }

  /**
   * Replaces the entity name (RFC 9553 Section 2.2.1).
   *
   * @param name name object; {@code null} clears the field
   */
  public void setName(Name name) {
    this.name = name;
  }

  /**
   * Returns nicknames (RFC 9553 Section 2.2.2).
   *
   * @return mutable {@code Id[Nickname]} map; never null
   */
  public Map<String, Nickname> getNicknames() {
    // empty not null — callers mutate
    if (nicknames == null) {
      nicknames = new LinkedHashMap<>();
    }
    return nicknames;
  }

  /**
   * Replaces nicknames (RFC 9553 Section 2.2.2).
   *
   * @param nicknames replacement map; {@code null} leaves the field null until
   *                  the next getter allocates an empty map
   */
  public void setNicknames(Map<String, Nickname> nicknames) {
    this.nicknames = nicknames;
  }

  /**
   * Returns organizations (RFC 9553 Section 2.2.3).
   *
   * @return mutable {@code Id[Organization]} map; never null
   */
  public Map<String, Organization> getOrganizations() {
    // empty not null — callers mutate
    if (organizations == null) {
      organizations = new LinkedHashMap<>();
    }
    return organizations;
  }

  /**
   * Replaces organizations (RFC 9553 Section 2.2.3).
   *
   * @param organizations replacement map; {@code null} leaves the field null
   *                      until the next getter allocates an empty map
   */
  public void setOrganizations(Map<String, Organization> organizations) {
    this.organizations = organizations;
  }

  /**
   * Returns speak-to-as (RFC 9553 Section 2.2.4).
   *
   * @return speak-to-as object; {@code null} if unset
   */
  public SpeakToAs getSpeakToAs() {
    return speakToAs;
  }

  /**
   * Replaces speak-to-as (RFC 9553 Section 2.2.4).
   *
   * @param speakToAs speak-to-as object; {@code null} clears the field
   */
  public void setSpeakToAs(SpeakToAs speakToAs) {
    this.speakToAs = speakToAs;
  }

  /**
   * Returns titles (RFC 9553 Section 2.2.5).
   *
   * @return mutable {@code Id[Title]} map; never null
   */
  public Map<String, Title> getTitles() {
    // empty not null — callers mutate
    if (titles == null) {
      titles = new LinkedHashMap<>();
    }
    return titles;
  }

  /**
   * Replaces titles (RFC 9553 Section 2.2.5).
   *
   * @param titles replacement map; {@code null} leaves the field null until
   *               the next getter allocates an empty map
   */
  public void setTitles(Map<String, Title> titles) {
    this.titles = titles;
  }

  /**
   * Returns email addresses (RFC 9553 Section 2.3.1).
   *
   * @return mutable {@code Id[EmailAddress]} map; never null
   */
  public Map<String, EmailAddress> getEmails() {
    // empty not null — callers mutate
    if (emails == null) {
      emails = new LinkedHashMap<>();
    }
    return emails;
  }

  /**
   * Replaces email addresses (RFC 9553 Section 2.3.1).
   *
   * @param emails replacement map; {@code null} leaves the field null until
   *               the next getter allocates an empty map
   */
  public void setEmails(Map<String, EmailAddress> emails) {
    this.emails = emails;
  }

  /**
   * Returns online services (RFC 9553 Section 2.3.2).
   *
   * @return mutable {@code Id[OnlineService]} map; never null
   */
  public Map<String, OnlineService> getOnlineServices() {
    // empty not null — callers mutate
    if (onlineServices == null) {
      onlineServices = new LinkedHashMap<>();
    }
    return onlineServices;
  }

  /**
   * Replaces online services (RFC 9553 Section 2.3.2).
   *
   * @param onlineServices replacement map; {@code null} leaves the field null
   *                       until the next getter allocates an empty map
   */
  public void setOnlineServices(Map<String, OnlineService> onlineServices) {
    this.onlineServices = onlineServices;
  }

  /**
   * Returns phone numbers (RFC 9553 Section 2.3.3).
   *
   * @return mutable {@code Id[Phone]} map; never null
   */
  public Map<String, Phone> getPhones() {
    // empty not null — callers mutate
    if (phones == null) {
      phones = new LinkedHashMap<>();
    }
    return phones;
  }

  /**
   * Replaces phone numbers (RFC 9553 Section 2.3.3).
   *
   * @param phones replacement map; {@code null} leaves the field null until
   *               the next getter allocates an empty map
   */
  public void setPhones(Map<String, Phone> phones) {
    this.phones = phones;
  }

  /**
   * Returns preferred languages (RFC 9553 Section 2.3.4).
   *
   * @return mutable {@code Id[LanguagePref]} map; never null
   */
  public Map<String, LanguagePref> getPreferredLanguages() {
    // empty not null — callers mutate
    if (preferredLanguages == null) {
      preferredLanguages = new LinkedHashMap<>();
    }
    return preferredLanguages;
  }

  /**
   * Replaces preferred languages (RFC 9553 Section 2.3.4).
   *
   * @param preferredLanguages replacement map; {@code null} leaves the field
   *                           null until the next getter allocates an empty
   *                           map
   */
  public void setPreferredLanguages(Map<String, LanguagePref> preferredLanguages) {
    this.preferredLanguages = preferredLanguages;
  }

  /**
   * Returns calendaring resources (RFC 9553 Section 2.4.1).
   *
   * @return mutable {@code Id[Calendar]} map; never null
   */
  public Map<String, Calendar> getCalendars() {
    // empty not null — callers mutate
    if (calendars == null) {
      calendars = new LinkedHashMap<>();
    }
    return calendars;
  }

  /**
   * Replaces calendaring resources (RFC 9553 Section 2.4.1).
   *
   * @param calendars replacement map; {@code null} leaves the field null until
   *                  the next getter allocates an empty map
   */
  public void setCalendars(Map<String, Calendar> calendars) {
    this.calendars = calendars;
  }

  /**
   * Returns scheduling addresses (RFC 9553 Section 2.4.2).
   *
   * @return mutable {@code Id[SchedulingAddress]} map; never null
   */
  public Map<String, SchedulingAddress> getSchedulingAddresses() {
    // empty not null — callers mutate
    if (schedulingAddresses == null) {
      schedulingAddresses = new LinkedHashMap<>();
    }
    return schedulingAddresses;
  }

  /**
   * Replaces scheduling addresses (RFC 9553 Section 2.4.2).
   *
   * @param schedulingAddresses replacement map; {@code null} leaves the field
   *                            null until the next getter allocates an empty
   *                            map
   */
  public void setSchedulingAddresses(Map<String, SchedulingAddress> schedulingAddresses) {
    this.schedulingAddresses = schedulingAddresses;
  }

  /**
   * Returns addresses (RFC 9553 Section 2.5.1).
   *
   * @return mutable {@code Id[Address]} map; never null
   */
  public Map<String, Address> getAddresses() {
    // empty not null — callers mutate
    if (addresses == null) {
      addresses = new LinkedHashMap<>();
    }
    return addresses;
  }

  /**
   * Replaces addresses (RFC 9553 Section 2.5.1).
   *
   * @param addresses replacement map; {@code null} leaves the field null until
   *                  the next getter allocates an empty map
   */
  public void setAddresses(Map<String, Address> addresses) {
    this.addresses = addresses;
  }

  /**
   * Returns cryptographic resources (RFC 9553 Section 2.6.1).
   *
   * @return mutable {@code Id[CryptoKey]} map; never null
   */
  public Map<String, CryptoKey> getCryptoKeys() {
    // empty not null — callers mutate
    if (cryptoKeys == null) {
      cryptoKeys = new LinkedHashMap<>();
    }
    return cryptoKeys;
  }

  /**
   * Replaces cryptographic resources (RFC 9553 Section 2.6.1).
   *
   * @param cryptoKeys replacement map; {@code null} leaves the field null
   *                   until the next getter allocates an empty map
   */
  public void setCryptoKeys(Map<String, CryptoKey> cryptoKeys) {
    this.cryptoKeys = cryptoKeys;
  }

  /**
   * Returns directories (RFC 9553 Section 2.6.2).
   *
   * @return mutable {@code Id[Directory]} map; never null
   */
  public Map<String, Directory> getDirectories() {
    // empty not null — callers mutate
    if (directories == null) {
      directories = new LinkedHashMap<>();
    }
    return directories;
  }

  /**
   * Replaces directories (RFC 9553 Section 2.6.2).
   *
   * @param directories replacement map; {@code null} leaves the field null
   *                    until the next getter allocates an empty map
   */
  public void setDirectories(Map<String, Directory> directories) {
    this.directories = directories;
  }

  /**
   * Returns links (RFC 9553 Section 2.6.3).
   *
   * @return mutable {@code Id[Link]} map; never null
   */
  public Map<String, Link> getLinks() {
    // empty not null — callers mutate
    if (links == null) {
      links = new LinkedHashMap<>();
    }
    return links;
  }

  /**
   * Replaces links (RFC 9553 Section 2.6.3).
   *
   * @param links replacement map; {@code null} leaves the field null until
   *              the next getter allocates an empty map
   */
  public void setLinks(Map<String, Link> links) {
    this.links = links;
  }

  /**
   * Returns media resources (RFC 9553 Section 2.6.4).
   *
   * @return mutable {@code Id[Media]} map; never null
   */
  public Map<String, Media> getMedia() {
    // empty not null — callers mutate
    if (media == null) {
      media = new LinkedHashMap<>();
    }
    return media;
  }

  /**
   * Replaces media resources (RFC 9553 Section 2.6.4).
   *
   * @param media replacement map; {@code null} leaves the field null until
   *              the next getter allocates an empty map
   */
  public void setMedia(Map<String, Media> media) {
    this.media = media;
  }

  /**
   * Returns localizations (RFC 9553 Section 2.7.1).
   *
   * @return mutable map of language tag to PatchObject; never null
   */
  public Map<String, Map<String, Object>> getLocalizations() {
    // empty not null — callers mutate
    if (localizations == null) {
      localizations = new LinkedHashMap<>();
    }
    return localizations;
  }

  /**
   * Replaces localizations (RFC 9553 Section 2.7.1).
   *
   * @param localizations replacement map; {@code null} leaves the field null
   *                      until the next getter allocates an empty map
   */
  public void setLocalizations(Map<String, Map<String, Object>> localizations) {
    this.localizations = localizations;
  }

  /**
   * Returns anniversaries (RFC 9553 Section 2.8.1).
   *
   * @return mutable {@code Id[Anniversary]} map; never null
   */
  public Map<String, Anniversary> getAnniversaries() {
    // empty not null — callers mutate
    if (anniversaries == null) {
      anniversaries = new LinkedHashMap<>();
    }
    return anniversaries;
  }

  /**
   * Replaces anniversaries (RFC 9553 Section 2.8.1).
   *
   * @param anniversaries replacement map; {@code null} leaves the field null
   *                      until the next getter allocates an empty map
   */
  public void setAnniversaries(Map<String, Anniversary> anniversaries) {
    this.anniversaries = anniversaries;
  }

  /**
   * Returns keywords (RFC 9553 Section 2.8.2).
   *
   * @return mutable map of keyword to {@link Boolean#TRUE}; never null
   */
  public Map<String, Boolean> getKeywords() {
    // empty not null — callers mutate
    if (keywords == null) {
      keywords = new LinkedHashMap<>();
    }
    return keywords;
  }

  /**
   * Replaces keywords (RFC 9553 Section 2.8.2).
   *
   * @param keywords replacement map; {@code null} leaves the field null until
   *                 the next getter allocates an empty map
   */
  public void setKeywords(Map<String, Boolean> keywords) {
    this.keywords = keywords;
  }

  /**
   * Returns notes (RFC 9553 Section 2.8.3).
   *
   * @return mutable {@code Id[Note]} map; never null
   */
  public Map<String, Note> getNotes() {
    // empty not null — callers mutate
    if (notes == null) {
      notes = new LinkedHashMap<>();
    }
    return notes;
  }

  /**
   * Replaces notes (RFC 9553 Section 2.8.3).
   *
   * @param notes replacement map; {@code null} leaves the field null until
   *              the next getter allocates an empty map
   */
  public void setNotes(Map<String, Note> notes) {
    this.notes = notes;
  }

  /**
   * Returns personal information (RFC 9553 Section 2.8.4).
   *
   * @return mutable {@code Id[PersonalInfo]} map; never null
   */
  public Map<String, PersonalInfo> getPersonalInfo() {
    // empty not null — callers mutate
    if (personalInfo == null) {
      personalInfo = new LinkedHashMap<>();
    }
    return personalInfo;
  }

  /**
   * Replaces personal information (RFC 9553 Section 2.8.4).
   *
   * @param personalInfo replacement map; {@code null} leaves the field null
   *                     until the next getter allocates an empty map
   */
  public void setPersonalInfo(Map<String, PersonalInfo> personalInfo) {
    this.personalInfo = personalInfo;
  }

  /**
   * Returns unmapped vCard properties (RFC 9555 Section 2.15.1).
   *
   * @return mutable list of {@link JCardProp}; never null
   */
  @JsonbProperty("vCardProps")
  @JsonbTypeAdapter(JsonbJCardPropListAdapter.class)
  public List<JCardProp> getVCardProps() {
    // empty not null — callers mutate
    if (vCardProps == null) {
      vCardProps = new ArrayList<>();
    }
    return vCardProps;
  }

  // Yasson read-name is the setter; JavaBeans keeps VCardProps for getVCard*
  /**
   * Replaces unmapped vCard properties (RFC 9555 Section 2.15.1). The JSON-B
   * read name is taken from this setter (Eclipse Yasson).
   *
   * @param vCardProps replacement list; {@code null} leaves the field null
   *                   until the next getter allocates an empty list
   */
  @JsonbProperty("vCardProps")
  @JsonbTypeAdapter(JsonbJCardPropListAdapter.class)
  public void setVCardProps(List<JCardProp> vCardProps) {
    this.vCardProps = vCardProps;
  }
  //</editor-fold>

  /**
   * {@inheritDoc} Also compares all Card properties listed in RFC 9553
   * Section 2 and {@code vCardProps}.
   *
   * @param obj other instance; {@code null} yields {@code false}
   * @return {@code true} when superclass fields and every Card field are equal
   */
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

  /**
   * {@inheritDoc} Mixes in every Card field.
   *
   * @return hash of superclass plus all Card fields
   */
  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), version, created, kind, language, members, prodId,
        relatedTo, uid, updated, name, nicknames, organizations, speakToAs, titles, emails,
        onlineServices, phones, preferredLanguages, calendars, schedulingAddresses, addresses,
        cryptoKeys, directories, links, media, localizations, anniversaries, keywords, notes,
        personalInfo, vCardProps);
  }
}
