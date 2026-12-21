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

/**
 * Media resource such as a photograph, avatar, or sound associated with the
 * entity represented by the Card (RFC 9553 Section 2.6.4).
 * <p>
 * Has all properties of {@link AbstractResource} (RFC 9553 Section 1.4.4).
 * {@code @type} MUST be {@code "Media"} if set, never {@code "Resource"}.
 * {@code kind} is mandatory on the wire. Enumerated kind values:
 * <ul>
 *   <li>{@code photo} — a photograph or avatar</li>
 *   <li>{@code sound} — audio media, e.g. pronunciation of the name</li>
 *   <li>{@code logo} — a graphic image or logo associated with the entity</li>
 * </ul>
 * {@code uri} is mandatory on the wire; embedded bits use a {@code data:} URI.
 * Stored on {@link Card#getMedia()} as {@code Id[Media]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Media extends AbstractResource {

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Media"}.
   */
  public Media() {
    super("Media");
  }
}
