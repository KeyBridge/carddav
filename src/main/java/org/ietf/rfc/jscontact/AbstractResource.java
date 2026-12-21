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
 * RFC 9553 Resource common fields. {@code @type} is never {@code Resource}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public abstract class AbstractResource extends AbstractJsContactObject {

  private String kind;
  private String uri;
  private String mediaType;
  private Map<String, Boolean> contexts;
  private Integer pref;
  private String label;

  protected AbstractResource() {
  }

  protected AbstractResource(String type) {
    super(type);
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getKind() {
    return kind;
  }

  public void setKind(String kind) {
    this.kind = kind;
  }

  public String getUri() {
    return uri;
  }

  public void setUri(String uri) {
    this.uri = uri;
  }

  public String getMediaType() {
    return mediaType;
  }

  public void setMediaType(String mediaType) {
    this.mediaType = mediaType;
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

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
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
    if (!super.equals(obj)) {
      return false;
    }
    AbstractResource other = (AbstractResource) obj;
    return Objects.equals(kind, other.kind)
        && Objects.equals(uri, other.uri)
        && Objects.equals(mediaType, other.mediaType)
        && Objects.equals(contexts, other.contexts)
        && Objects.equals(pref, other.pref)
        && Objects.equals(label, other.label);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), kind, uri, mediaType, contexts, pref, label);
  }
}
