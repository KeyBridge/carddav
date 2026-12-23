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
package org.ietf.rfc.carddav;

import org.ietf.rfc.carddav.util.AddressBookReader;
import org.ietf.rfc.carddav.util.AddressBookWriter;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.builder.VCardBuilder;
import org.junit.Assert;
import org.junit.Test;

/**
 * AddressBook JSON round-trip. Body is vCard; href is the resource id.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class AddressBookRoundTripTest {

  @Test
  public void roundTrip() {
    VCard vcard = new VCardBuilder().person();
    AddressBook book = new AddressBook();
    book.setHref("/addressbooks/user/");
    book.setDescription("personal");
    book.addAddressObject("/addressbooks/user/" + vcard.firstValue("UID") + ".vcf", vcard);
    String json = new AddressBookWriter().write(book);
    AddressBook again = new AddressBookReader().read(json);
    Assert.assertEquals(book.getHref(), again.getHref());
    Assert.assertEquals(vcard.firstValue("UID"),
        again.getAddressObjects().get(0).getVcard().firstValue("UID"));
    Assert.assertEquals(book.getAddressObjects().get(0).getHref(),
        again.getAddressObjects().get(0).getHref());
    Assert.assertTrue(again.duplicateUids().isEmpty());
  }
}
