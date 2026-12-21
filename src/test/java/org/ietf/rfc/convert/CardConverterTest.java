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

import org.ietf.rfc.jscontact.Card;
import org.ietf.rfc.jscontact.EmailAddress;
import org.ietf.rfc.jscontact.JCardProp;
import org.ietf.rfc.jscontact.builder.CardBuilder;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.VCardProperty;
import org.ietf.rfc.vcard.builder.VCardBuilder;
import org.junit.Assert;
import org.junit.Test;

/**
 * RFC 9555 converter tests.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class CardConverterTest {

  private final CardConverter converter = Rfc9555CardConverter.getInstance();

  @Test
  public void figure45VCardPropsFromConverter() {
    VCard v = new VCard();
    VCardProperty p = new VCardProperty("X-FOO", "World!");
    p.setGroup("item1");
    p.addParameter("X-BAR", "Hello");
    v.addProperty(p);
    Card card = converter.toJsContact(v);
    Assert.assertFalse(card.getVCardProps().isEmpty());
    JCardProp jp = card.getVCardProps().get(0);
    Assert.assertEquals("x-foo", jp.getName());
    Assert.assertEquals("Hello", jp.getParameters().get("x-bar"));
    Assert.assertEquals("item1", jp.getParameters().get("group"));
  }

  @Test
  public void figure46VCardParamsOnEmail() {
    VCard v = new VCard();
    v.addProperty("UID", "urn:uuid:e");
    VCardProperty email = new VCardProperty("EMAIL", "jane_doe@example.com");
    email.addParameter("X-FOO", "Bar");
    v.addProperty(email);
    Card card = converter.toJsContact(v);
    EmailAddress e = card.primaryEmail();
    Assert.assertEquals("jane_doe@example.com", e.getAddress());
    Assert.assertEquals("Bar", e.getVCardParams().get("x-foo"));
  }

  @Test
  public void propIdAndTel() {
    VCard v = new VCard();
    v.addProperty("UID", "u");
    VCardProperty tel = new VCardProperty("TEL", "tel:+1-201-555-0123");
    tel.addParameter("PROP-ID", "tel3");
    tel.addParameter("TYPE", "work");
    v.addProperty(tel);
    Card card = converter.toJsContact(v);
    Assert.assertTrue(card.getPhones().containsKey("tel3"));
    Assert.assertEquals("tel:+1-201-555-0123", card.getPhones().get("tel3").getNumber());
    Assert.assertTrue(card.getPhones().get("tel3").getContexts().containsKey("work"));
  }

  @Test
  public void missingUidIsStable() {
    VCard v = new VCard();
    v.addProperty("FN", "Stable Person");
    String a = converter.toJsContact(v).getUid();
    String b = converter.toJsContact(v).getUid();
    Assert.assertEquals(a, b);
    Assert.assertTrue(a.startsWith("urn:uuid:"));
  }

  @Test
  public void loremVCardToCardToVCard() {
    VCard v = new VCardBuilder().person();
    Card card = converter.toJsContact(v);
    Assert.assertEquals(v.firstValue("UID"), card.getUid());
    Assert.assertEquals(v.firstValue("EMAIL"), card.primaryEmail().getAddress());
    VCard back = converter.toVCard(card);
    Assert.assertEquals(v.firstValue("FN"), back.firstValue("FN"));
    Assert.assertEquals(v.firstValue("EMAIL"), back.firstValue("EMAIL"));
  }

  @Test
  public void loremCardToVCardToCard() {
    Card card = new CardBuilder().person();
    VCard v = converter.toVCard(card);
    Card back = converter.toJsContact(v);
    Assert.assertEquals(card.getUid(), back.getUid());
    Assert.assertEquals(card.primaryEmail().getAddress(), back.primaryEmail().getAddress());
    Assert.assertEquals(card.getName().getFull(), back.getName().getFull());
  }

  @Test
  public void appendixAGroups() {
    Card card = new CardBuilder().person();
    VCard v = converter.toVCard(card);
    Assert.assertNotNull(v.first("FN"));
    Assert.assertNotNull(v.first("N"));
    Assert.assertNotNull(v.first("EMAIL"));
    Assert.assertNotNull(v.first("TEL"));
    Assert.assertNotNull(v.first("ADR"));
    Assert.assertNotNull(v.first("UID"));
  }
}
