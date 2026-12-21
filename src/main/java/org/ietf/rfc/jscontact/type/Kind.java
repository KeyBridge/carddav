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
package org.ietf.rfc.jscontact.type;

/**
 * RFC 9553 Section 2.1.4 enumerated {@code kind} tokens for a Card.
 * <p>
 * {@code kind} is an optional String on the Card (default {@code individual}) that names the
 * entity the Card represents. RFC 9553 Section 1.7.5 makes the tokens case-sensitive and
 * restricts what implementations MAY set to the IANA-registered values below plus
 * vendor-specific names (Section 1.8.2). This type is a holder of public String constants
 * rather than a Java enum so an unknown or vendor token on the wire survives JSON-B as the
 * same String; it is not coerced, rejected, or dropped.
 * <p>
 * Implementations MUST only set IANA-registered or vendor-specific values. They MUST still
 * preserve tokens they do not recognize.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Kind {

  // String not enum — unknown/vendor tokens must round-trip (RFC 9553 §1.7.5, §1.8.2)

  /**
   * RFC 9553 Section 2.1.4: a single person. Default when Card {@code kind} is omitted.
   */
  public static final String INDIVIDUAL = "individual";
  /**
   * RFC 9553 Section 2.1.4: a group of people or entities. When this token is set,
   * {@code members} (Section 2.1.6) MAY name member Card uids; a group Card without
   * {@code members} is still valid.
   */
  public static final String GROUP = "group";
  /**
   * RFC 9553 Section 2.1.4: an organization.
   */
  public static final String ORG = "org";
  /**
   * RFC 9553 Section 2.1.4: a named location.
   */
  public static final String LOCATION = "location";
  /**
   * RFC 9553 Section 2.1.4: a device such as an appliance, a computer, or a network element.
   */
  public static final String DEVICE = "device";
  /**
   * RFC 9553 Section 2.1.4: a software application.
   */
  public static final String APPLICATION = "application";

  /**
   * Not instantiable; IANA tokens live as public String constants.
   */
  private Kind() {
  }
}
