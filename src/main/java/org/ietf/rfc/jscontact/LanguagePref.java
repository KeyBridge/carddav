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
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import jakarta.json.bind.annotation.JsonbTypeAdapter;
import org.ietf.rfc.jscontact.util.JsonbLocaleAdapter;


/**
 * RFC 9553 LanguagePref.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class LanguagePref extends AbstractJsContactObject {

  @JsonbTypeAdapter(JsonbLocaleAdapter.class)
  private Locale language;
  private Map<String, Boolean> contexts;
  private Integer pref;

  public LanguagePref() {
    super("LanguagePref");
  }


  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public Locale getLanguage() {
    return language;
  }

  public void setLanguage(Locale language) {
    this.language = language;
  }
  public Map<String, Boolean> getContexts() {
    if (contexts == null) {
      contexts = new LinkedHashMap<>();
    }
    return contexts;
  }

  public void setContexts(Map<String, Boolean> contexts) {
    this.contexts = contexts;
  }
  public Integer getPref() {
    return pref;
  }

  public void setPref(Integer pref) {
    this.pref = pref;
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
    LanguagePref other = (LanguagePref) obj;
    if (!super.equals(obj)) {
      return false;
    }
    return Objects.equals(language, other.language)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), language, contexts, pref);
  }
}
