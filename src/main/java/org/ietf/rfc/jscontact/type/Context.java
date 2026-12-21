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
 * RFC 9553 {@code contexts} map keys for contact information.
 * <p>
 * {@code contexts} is {@code String[Boolean]} (Section 1.5.1): each key is a context token and
 * each boolean MUST be {@code true}. The common enumerated tokens are {@link #PRIVATE} and
 * {@link #WORK}. Address objects (Section 2.5.1.1) additionally allow {@link #BILLING} and
 * {@link #DELIVERY}. Properties that use {@code contexts} MAY define further tokens.
 * <p>
 * Tokens are case-sensitive (Section 1.7.5). This type is a holder of public String constants
 * rather than a Java enum so an unknown or vendor-specific token (Section 1.8.2) survives
 * JSON-B as the same String instead of being rejected at mapping time.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Context {

  // String not enum — unknown/vendor tokens must round-trip (RFC 9553 §1.7.5, §1.8.2)

  /**
   * RFC 9553 Section 1.5.1 common context: contact information that may be used in a private
   * context.
   */
  public static final String PRIVATE = "private";
  /**
   * RFC 9553 Section 1.5.1 common context: contact information that may be used in a
   * professional context.
   */
  public static final String WORK = "work";
  /**
   * RFC 9553 Section 2.5.1.1 Address-only context: an address to be used for billing. Not a
   * Section 1.5.1 common context.
   */
  public static final String BILLING = "billing";
  /**
   * RFC 9553 Section 2.5.1.1 Address-only context: an address to be used for delivering
   * physical items. Not a Section 1.5.1 common context.
   */
  public static final String DELIVERY = "delivery";

  /**
   * Not instantiable; context tokens live as public String constants.
   */
  private Context() {
  }
}
