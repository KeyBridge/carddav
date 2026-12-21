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
package org.ietf.rfc.jscontact.builder;

import com.thedeanda.lorem.Lorem;
import com.thedeanda.lorem.LoremIpsum;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import org.ietf.rfc.jscontact.Address;
import org.ietf.rfc.jscontact.AddressComponent;
import org.ietf.rfc.jscontact.Card;
import org.ietf.rfc.jscontact.EmailAddress;
import org.ietf.rfc.jscontact.Name;
import org.ietf.rfc.jscontact.NameComponent;
import org.ietf.rfc.jscontact.Phone;
import org.ietf.rfc.jscontact.type.Context;
import org.ietf.rfc.jscontact.type.Kind;

/**
 * Lorem-ipsum Card factory for tests.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class CardBuilder {

  private final Lorem lorem = LoremIpsum.getInstance();

  public Card person() {
    Card card = Card.getInstance("urn:uuid:" + UUID.randomUUID());
    card.setKind(Kind.INDIVIDUAL);
    card.setLanguage(Locale.US);
    card.setCreated(Instant.parse("2022-09-30T14:35:10Z"));
    card.setProdId("lib-carddav-test");
    Name name = new Name();
    name.setIsOrdered(Boolean.TRUE);
    NameComponent given = new NameComponent();
    given.setKind("given");
    given.setValue(lorem.getFirstName());
    NameComponent surname = new NameComponent();
    surname.setKind("surname");
    surname.setValue(lorem.getLastName());
    name.addComponent(given);
    name.addComponent(surname);
    name.setFull(given.getValue() + " " + surname.getValue());
    card.setName(name);
    EmailAddress email = new EmailAddress();
    email.setAddress(lorem.getEmail());
    email.getContexts().put(Context.WORK, Boolean.TRUE);
    email.setPref(1);
    card.addEmail(email);
    Phone phone = new Phone();
    phone.setNumber("tel:+1-555-0100");
    phone.getFeatures().put("voice", Boolean.TRUE);
    phone.setPref(1);
    card.addPhone(phone);
    Address address = new Address();
    address.setIsOrdered(Boolean.TRUE);
    address.setCountryCode("US");
    AddressComponent locality = new AddressComponent();
    locality.setKind("locality");
    locality.setValue(lorem.getCity());
    address.addComponent(locality);
    card.addAddress(address);
    return card;
  }
}
