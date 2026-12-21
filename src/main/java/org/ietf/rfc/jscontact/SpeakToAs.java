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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;


/**
 * RFC 9553 SpeakToAs.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class SpeakToAs extends AbstractJsContactObject {

  private String grammaticalGender;
  private Map<String, Pronouns> pronouns;

  public SpeakToAs() {
    super("SpeakToAs");
  }


  public String addPronouns(Pronouns value) {
    String id = org.ietf.rfc.jscontact.util.IdUtility.nextId();
    getPronouns().put(id, value);
    return id;
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getGrammaticalGender() {
    return grammaticalGender;
  }

  public void setGrammaticalGender(String grammaticalGender) {
    this.grammaticalGender = grammaticalGender;
  }
  public Map<String, Pronouns> getPronouns() {
    if (pronouns == null) {
      pronouns = new LinkedHashMap<>();
    }
    return pronouns;
  }

  public void setPronouns(Map<String, Pronouns> pronouns) {
    this.pronouns = pronouns;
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
    SpeakToAs other = (SpeakToAs) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(grammaticalGender, other.grammaticalGender)
        && Objects.equals(pronouns, other.pronouns);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), grammaticalGender, pronouns);
  }
}
