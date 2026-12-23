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
package org.ietf.rfc.carddav.util;

import jakarta.json.bind.adapter.JsonbAdapter;
import org.ietf.rfc.vcard.VCard;
import org.ietf.rfc.vcard.util.VCardReader;
import org.ietf.rfc.vcard.util.VCardWriter;

/**
 * JSON-B adapter: AddressObject body is RFC 6350 vCard text on the wire.
 *
 * @author Key Bridge
 * @since v2.0.0 created 2026-12-23
 */
public class JsonbVCardTextAdapter implements JsonbAdapter<VCard, String> {

  @Override
  public String adaptToJson(VCard obj) {
    if (obj == null) {
      return null;
    }
    return new VCardWriter().write(obj);
  }

  @Override
  public VCard adaptFromJson(String obj) {
    if (obj == null || obj.isEmpty()) {
      return null;
    }
    return new VCardReader().read(obj);
  }
}
