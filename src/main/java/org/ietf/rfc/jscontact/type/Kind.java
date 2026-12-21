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
 * RFC 9553 Card.kind enumerated values. Fields are String so unknown tokens survive.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class Kind {

  public static final String INDIVIDUAL = "individual";
  public static final String GROUP = "group";
  public static final String ORG = "org";
  public static final String LOCATION = "location";
  public static final String DEVICE = "device";
  public static final String APPLICATION = "application";

  private Kind() {
  }
}
