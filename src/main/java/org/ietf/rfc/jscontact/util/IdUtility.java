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
 * Helpers for RFC 9553 Section 1.4.1 Id values and RFC 9555 Section 2.1.1 Card uid synthesis.
 * <p>
 * An Id is a String of 1 to 255 octets drawn from the RFC 4648 Section 5 URL-and-filename-safe
 * base64url alphabet excluding pad ({@code =}): ASCII {@code A-Za-z0-9}, hyphen ({@code -}),
 * and underscore ({@code _}). JSContact uses Id keys on unordered maps (emails, phones, and
 * the rest). Keys MUST be preserved across versions of the same Card. There is no uniqueness
 * constraint across maps or Cards (Section 1.4.1). RFC 9555 Section 2.1.2 leaves identifier
 * generation to the implementation so long as the result is a valid Id.
 * <p>
 * {@link #nextId()} allocates such a key (UUID text; hyphen is in the Id alphabet).
 * {@link #uidFromSeed(String)} is a different contract: Card {@code uid} (RFC 9553
 * Section 2.1.9) is a String, typically a {@code urn:uuid:} URN, not an Id map key. RFC 9555
 * Section 2.1.1 requires a uid when converting a vCard that has none, and SHOULD keep that
 * value stable across conversions of the same vCard.
 * @author Key Bridge
 * @since v1.0.0 created 2026-12-21
 */
public class IdUtility {

  /**
   * Not instantiable; Id and uid helpers are static.
   */
  private IdUtility() {
  }

  /**
   * Allocates a new RFC 9553 Section 1.4.1 Id for an add-to-map helper.
   * <p>
   * The value is UUID version 4 text (36 octets, hyphens included). Hyphen is in the Id
   * alphabet; the string contains no {@code /} and is within 1–255 octets. Callers that need a
   * caller-supplied key should use the matching {@code put} helper instead.
   * @return new Id string; never {@code null}
   */
  public static String nextId() {
    return UUID.randomUUID().toString();
  }

  /**
   * Stable Card {@code uid} for a vCard that has no UID (RFC 9555 Section 2.1.1).
   * <p>
   * RFC 9553 Section 2.1.9 makes {@code uid} mandatory and prefers a URN in the UUID namespace.
   * This method returns {@code urn:uuid:} plus a RFC 4122 version-5 UUID: SHA-1 of the DNS
   * namespace UUID and the UTF-8 {@code seed}. The same seed therefore yields the same uid.
   * This is name-based (version 5), not the version-4 random uid RFC 9553 Section 2.1.9
   * recommends for newly created Cards.
   * @param seed canonical property walk of the vCard; required, not {@code null}
   * @return {@code urn:uuid:} plus the version-5 UUID; never {@code null}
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

  /**
   * RFC 4122 16-octet big-endian layout of a UUID, for SHA-1 input to {@link #uidFromSeed(String)}.
   * @param uuid namespace or other UUID; required, not {@code null}
   * @return 16-byte array, most-significant bits first; never {@code null}
   */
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
