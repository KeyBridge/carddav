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
 * Link to a resource that does not fit any other use-case-specific resource
 * property (RFC 9553 Section 2.6.3).
 * <p>
 * Has all properties of {@link AbstractResource} (RFC 9553 Section 1.4.4).
 * {@code @type} MUST be {@code "Link"} if set, never {@code "Resource"}.
 * {@code kind} is optional. Enumerated kind values:
 * <ul>
 *   <li>{@code contact} — a URI by which the entity may be contacted,
 *       including web forms or other media that require user interaction</li>
 * </ul>
 * {@code uri} is mandatory on the wire. Stored on {@link Card#getLinks()} as
 * {@code Id[Link]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Link extends AbstractResource {

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Link"}.
   */
  public Link() {
    super("Link");
  }
}
