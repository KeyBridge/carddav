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

import java.time.Instant;
import org.ietf.rfc.jscontact.builder.CardBuilder;
import org.ietf.rfc.jscontact.util.CardReader;
import org.ietf.rfc.jscontact.util.CardWriter;
import org.junit.Assert;
import org.junit.Test;

/**
 * JSON-B round-trips for Card reader/writer and accessors.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class CardRoundTripTest {

  @Test
  public void figure6() {
    String json = "{\n"
        + "  \"@type\": \"Card\",\n"
        + "  \"version\": \"1.0\",\n"
        + "  \"uid\": \"22B2C7DF-9120-4969-8460-05956FE6B065\",\n"
        + "  \"kind\": \"individual\",\n"
        + "  \"name\": {\n"
        + "    \"components\": [\n"
        + "      { \"kind\": \"given\", \"value\": \"John\" },\n"
        + "      { \"kind\": \"surname\", \"value\": \"Doe\" }\n"
        + "    ],\n"
        + "    \"isOrdered\": true\n"
        + "  }\n"
        + "}";
    Card card = new CardReader().read(json);
    Assert.assertEquals("Card", card.getType());
    Assert.assertEquals("1.0", card.getVersion());
    Assert.assertEquals("22B2C7DF-9120-4969-8460-05956FE6B065", card.getUid());
    Assert.assertEquals("individual", card.getKind());
    Assert.assertEquals("John", card.getName().getComponents().get(0).getValue());
    String written = new CardWriter().write(card);
    Card again = new CardReader().read(written);
    Assert.assertEquals(card.getUid(), again.getUid());
    Assert.assertEquals(card.displayName(), again.displayName());
  }

  @Test
  public void unknownKindSurvives() {
    String json = "{\"@type\":\"Card\",\"version\":\"1.0\",\"uid\":\"u1\",\"kind\":\"x-vendor.foo\"}";
    Card card = new CardReader().read(json);
    Assert.assertEquals("x-vendor.foo", card.getKind());
    Card again = new CardReader().read(new CardWriter().write(card));
    Assert.assertEquals("x-vendor.foo", again.getKind());
  }

  @Test
  public void figure41Anniversary() {
    String json = "{\n"
        + "  \"@type\": \"Card\",\n"
        + "  \"version\": \"1.0\",\n"
        + "  \"uid\": \"anniv\",\n"
        + "  \"anniversaries\": {\n"
        + "    \"k8\": {\n"
        + "      \"kind\": \"birth\",\n"
        + "      \"date\": { \"year\": 1953, \"month\": 4, \"day\": 15 }\n"
        + "    },\n"
        + "    \"k9\": {\n"
        + "      \"kind\": \"death\",\n"
        + "      \"date\": {\n"
        + "        \"@type\": \"Timestamp\",\n"
        + "        \"utc\": \"2019-10-15T23:10:00Z\"\n"
        + "      }\n"
        + "    }\n"
        + "  }\n"
        + "}";
    Card card = new CardReader().read(json);
    Assert.assertTrue(card.getAnniversaries().get("k8").getDate() instanceof PartialDate);
    PartialDate pd = (PartialDate) card.getAnniversaries().get("k8").getDate();
    Assert.assertEquals(Integer.valueOf(1953), pd.getYear());
    Assert.assertTrue(card.getAnniversaries().get("k9").getDate() instanceof Timestamp);
    Timestamp ts = (Timestamp) card.getAnniversaries().get("k9").getDate();
    Assert.assertEquals(Instant.parse("2019-10-15T23:10:00Z"), ts.getUtc());
  }

  @Test
  public void figure45VCardPropsJson() {
    String json = "{\n"
        + "  \"@type\": \"Card\",\n"
        + "  \"version\": \"1.0\",\n"
        + "  \"uid\": \"xfoo\",\n"
        + "  \"vCardProps\": [\n"
        + "    [\"x-foo\", {\"x-bar\": \"Hello\", \"group\": \"item1\"}, \"unknown\", \"World!\"]\n"
        + "  ]\n"
        + "}";
    Card card = new CardReader().read(json);
    Assert.assertEquals(1, card.getVCardProps().size());
    JCardProp prop = card.getVCardProps().get(0);
    Assert.assertEquals("x-foo", prop.getName());
    Assert.assertEquals("Hello", prop.getParameters().get("x-bar"));
    Assert.assertEquals("item1", prop.getParameters().get("group"));
    Assert.assertEquals("World!", prop.getValues().get(0));
    Card again = new CardReader().read(new CardWriter().write(card));
    Assert.assertEquals("x-foo", again.getVCardProps().get(0).getName());
  }

  @Test
  public void vCardParamsAndNameJson() {
    String json = "{\n"
        + "  \"@type\": \"Card\",\n"
        + "  \"version\": \"1.0\",\n"
        + "  \"uid\": \"hatches\",\n"
        + "  \"emails\": {\n"
        + "    \"e1\": {\n"
        + "      \"address\": \"jane_doe@example.com\",\n"
        + "      \"vCardName\": \"EMAIL\",\n"
        + "      \"vCardParams\": { \"x-foo\": \"Bar\" }\n"
        + "    }\n"
        + "  }\n"
        + "}";
    Card card = new CardReader().read(json);
    EmailAddress email = card.getEmails().get("e1");
    Assert.assertEquals("EMAIL", email.getVCardName());
    Assert.assertEquals("Bar", email.getVCardParams().get("x-foo"));
    Card again = new CardReader().read(new CardWriter().write(card));
    Assert.assertEquals("EMAIL", again.getEmails().get("e1").getVCardName());
    Assert.assertEquals("Bar", again.getEmails().get("e1").getVCardParams().get("x-foo"));
  }

  @Test
  public void loremAccessorsAndRoundTrip() {
    Card card = new CardBuilder().person();
    Assert.assertNotNull(card.primaryEmail());
    Assert.assertNotNull(card.primaryPhone());
    Assert.assertFalse(card.emailValues().isEmpty());
    String json = new CardWriter().write(card);
    Assert.assertTrue(json.contains("\"@type\""));
    Assert.assertTrue(json.contains("\"emails\""));
    Card again = new CardReader().read(json);
    Assert.assertEquals(card.getUid(), again.getUid());
    Assert.assertEquals(card.primaryEmail().getAddress(), again.primaryEmail().getAddress());
    Assert.assertEquals(card.getName().getFull(), again.getName().getFull());
  }
}
