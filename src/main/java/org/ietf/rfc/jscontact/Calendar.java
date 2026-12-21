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
 * Calendaring resource of the entity represented by the Card (RFC 9553
 * Section 2.4.1).
 * <p>
 * Has all properties of {@link AbstractResource} (RFC 9553 Section 1.4.4).
 * {@code @type} MUST be {@code "Calendar"} if set, never {@code "Resource"}.
 * {@code kind} is mandatory on the wire. Enumerated kind values:
 * <ul>
 *   <li>{@code calendar} — a calendar that contains entries such as events or
 *       tasks</li>
 *   <li>{@code freeBusy} — a resource that allows free-busy lookups</li>
 * </ul>
 * {@code uri} is mandatory on the wire (RFC 3986 URI). Stored on
 * {@link Card#getCalendars()} as {@code Id[Calendar]}.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Calendar extends AbstractResource {

  /**
   * Default no-arg constructor. Sets {@code @type} to {@code "Calendar"}.
   */
  public Calendar() {
    super("Calendar");
  }
}
