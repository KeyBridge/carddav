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
package org.ietf.rfc.vcard.builder;

import com.thedeanda.lorem.Lorem;
import com.thedeanda.lorem.LoremIpsum;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.VCardProperty;

/**
 * Lorem-ipsum VCard factory for tests.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class VCardBuilder {

  private final Lorem lorem = LoremIpsum.getInstance();

  public VCard person() {
    VCard v = new VCard();
    v.addProperty("UID", "urn:uuid:" + UUID.randomUUID());
    v.addProperty("FN", lorem.getName());
    VCardProperty n = new VCardProperty();
    n.setName("N");
    List<List<String>> s = new ArrayList<>();
    s.add(list(lorem.getLastName()));
    s.add(list(lorem.getFirstName()));
    s.add(list(""));
    s.add(list(""));
    s.add(list(""));
    s.add(list(""));
    s.add(list(""));
    n.setStructuredValues(s);
    v.addProperty(n);
    VCardProperty email = new VCardProperty("EMAIL", lorem.getEmail());
    email.addParameter("TYPE", "work");
    email.addParameter("PREF", "1");
    v.addProperty(email);
    VCardProperty tel = new VCardProperty("TEL", "tel:+1-555-0100");
    tel.addParameter("TYPE", "voice");
    v.addProperty(tel);
    return v;
  }

  private static List<String> list(String v) {
    List<String> l = new ArrayList<>();
    l.add(v);
    return l;
  }
}
