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
package org.ietf.rfc.jscontact.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * RFC 9553 Id values: URL-safe base64url alphabet without pad, 1..255 octets.
 *
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class IdUtility {

  private IdUtility() {
  }

  /**
   * Allocate a new Id for an add-to-map helper.
   *
   * @return UUID string (hyphens allowed in the Id alphabet)
   */
  public static String nextId() {
    return UUID.randomUUID().toString();
  }

  /**
   * Stable uid for a vCard that has no UID (RFC 9555 §2.1.1).
   * UUIDv5-style SHA-1 of the canonical seed in the DNS namespace.
   *
   * @param seed canonical property walk of the vCard
   * @return urn:uuid:...
   */
  public static String uidFromSeed(String seed) {
    // SHA-1 of DNS namespace UUID + seed, RFC 4122 version 5
    UUID ns = UUID.fromString("6ba7b810-9dad-11d1-80b4-00c04fd430c8");
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-1");
      md.update(toBytes(ns));
      md.update(seed.getBytes(StandardCharsets.UTF_8));
      byte[] hash = md.digest();
      hash[6] = (byte) ((hash[6] & 0x0f) | 0x50);
      hash[8] = (byte) ((hash[8] & 0x3f) | 0x80);
      long msb = 0;
      long lsb = 0;
      for (int i = 0; i < 8; i++) {
        msb = (msb << 8) | (hash[i] & 0xff);
      }
      for (int i = 8; i < 16; i++) {
        lsb = (lsb << 8) | (hash[i] & 0xff);
      }
      return "urn:uuid:" + new UUID(msb, lsb).toString();
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-1 required for uid generation", e);
    }
  }

  private static byte[] toBytes(UUID uuid) {
    byte[] out = new byte[16];
    long msb = uuid.getMostSignificantBits();
    long lsb = uuid.getLeastSignificantBits();
    for (int i = 7; i >= 0; i--) {
      out[i] = (byte) (msb & 0xff);
      msb >>= 8;
    }
    for (int i = 15; i >= 8; i--) {
      out[i] = (byte) (lsb & 0xff);
      lsb >>= 8;
    }
    return out;
  }
}
