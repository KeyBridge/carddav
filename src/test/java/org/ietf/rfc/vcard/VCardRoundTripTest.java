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
package org.ietf.rfc.vcard;

import org.ietf.rfc.jcard.util.JCardReader;
import org.ietf.rfc.jcard.util.JCardWriter;
import org.ietf.rfc.vcard.builder.VCardBuilder;
import org.ietf.rfc.vcard.util.VCardReader;
import org.ietf.rfc.vcard.util.VCardWriter;
import org.junit.Assert;
import org.junit.Test;

/**
 * vCard text and jCard round-trips.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardRoundTripTest {

  @Test
  public void foldedLineAndRfc6868() {
    String text = "BEGIN:VCARD\r\n"
        + "VERSION:4.0\r\n"
        + "FN:John Doe\r\n"
        + "NOTE:This is a long note that should be folded when written because it exce"
        + "eds seventy five octets in length for sure now.\r\n"
        + "EMAIL;X-FOO=Bar^nBaz:user@example.com\r\n"
        + "N:Doe;John;;;;;\r\n"
        + "END:VCARD\r\n";
    VCard v = new VCardReader().read(text);
    Assert.assertEquals("John Doe", v.firstValue("FN"));
    Assert.assertEquals("user@example.com", v.firstValue("EMAIL"));
    Assert.assertEquals("Bar\nBaz", v.first("EMAIL").parameter("X-FOO"));
    VCardProperty n = v.first("N");
    Assert.assertEquals("Doe", n.getStructuredValues().get(0).get(0));
    Assert.assertEquals("John", n.getStructuredValues().get(1).get(0));
    String written = new VCardWriter().write(v);
    Assert.assertTrue(written.startsWith("BEGIN:VCARD\r\nVERSION:4.0\r\n"));
    VCard again = new VCardReader().read(written);
    Assert.assertEquals("John Doe", again.firstValue("FN"));
    Assert.assertEquals("user@example.com", again.firstValue("EMAIL"));
  }

  @Test
  public void loremTextRoundTrip() {
    VCard v = new VCardBuilder().person();
    String text = new VCardWriter().write(v);
    VCard again = new VCardReader().read(text);
    Assert.assertEquals(v.firstValue("FN"), again.firstValue("FN"));
    Assert.assertEquals(v.firstValue("EMAIL"), again.firstValue("EMAIL"));
    Assert.assertEquals(v.firstValue("UID"), again.firstValue("UID"));
  }

  @Test
  public void jCardRoundTrip() {
    VCard v = new VCardBuilder().person();
    String json = new JCardWriter().write(v);
    Assert.assertTrue(json.contains("\"vcard\""));
    VCard again = new JCardReader().read(json);
    Assert.assertEquals(v.firstValue("FN"), again.firstValue("FN"));
    Assert.assertEquals(v.firstValue("EMAIL"), again.firstValue("EMAIL"));
  }

  @Test
  public void rfc7095AppendixShape() {
    String json = "[\"vcard\",[\n"
        + "  [\"version\", {}, \"text\", \"4.0\"],\n"
        + "  [\"fn\", {}, \"text\", \"John Doe\"],\n"
        + "  [\"n\", {}, \"text\", [\"Doe\", \"John\", \"\", \"\", \"\"]]\n"
        + "]]";
    VCard v = new JCardReader().read(json);
    Assert.assertEquals("John Doe", v.firstValue("FN"));
    Assert.assertEquals("Doe", v.first("N").getStructuredValues().get(0).get(0));
  }
}
