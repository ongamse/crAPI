/*
 * Licensed under the Apache License, Version 2.0 (the “License”);
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an “AS IS” BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.crapi.utils;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Immutable, validated plain addr-spec (local@domain). The only way to obtain an instance is {@link
 * #parse(String)}, which validates the input against a strict pattern and rebuilds the address
 * character by character from fixed server-side allow-list constants. Quoted strings, comments,
 * display names, whitespace, control characters (CR/LF) and multiple recipients are rejected.
 */
public final class ValidatedEmailAddress {

  /** Strict addr-spec: no quoted strings, comments, display names, whitespace or control chars. */
  private static final Pattern EMAIL_PATTERN =
      Pattern.compile(
          "^([A-Za-z0-9._%+\\-]{1,64})@([A-Za-z0-9](?:[A-Za-z0-9.\\-]{0,253})\\.[A-Za-z]{2,63})$");

  private static final String LOCAL_PART_CHARS =
      "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789._%+-";
  private static final String DOMAIN_CHARS =
      "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.-";

  private final String localPart;
  private final String domain;

  private ValidatedEmailAddress(String localPart, String domain) {
    this.localPart = localPart;
    this.domain = domain;
  }

  /**
   * @param candidate untrusted address text
   * @return the validated address, or empty when the input is not a single plain addr-spec
   */
  public static Optional<ValidatedEmailAddress> parse(String candidate) {
    if (candidate == null) {
      return Optional.empty();
    }
    Matcher matcher = EMAIL_PATTERN.matcher(candidate.trim());
    if (!matcher.matches()) {
      return Optional.empty();
    }
    String local = canonicalize(matcher.group(1), LOCAL_PART_CHARS, '_');
    String dom = canonicalize(matcher.group(2), DOMAIN_CHARS, '-');
    return Optional.of(new ValidatedEmailAddress(local, dom));
  }

  /** Re-creates a string using only characters looked up from the given allow-list constant. */
  private static String canonicalize(String value, String allowed, char fallback) {
    StringBuilder sb = new StringBuilder(value.length());
    for (int i = 0; i < value.length(); i++) {
      int idx = allowed.indexOf(value.charAt(i));
      sb.append(idx >= 0 ? allowed.charAt(idx) : fallback);
    }
    return sb.toString();
  }

  public String getLocalPart() {
    return localPart;
  }

  public String getDomain() {
    return domain;
  }

  public String getAddress() {
    return localPart + "@" + domain;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof ValidatedEmailAddress)) {
      return false;
    }
    ValidatedEmailAddress other = (ValidatedEmailAddress) o;
    return localPart.equals(other.localPart) && domain.equals(other.domain);
  }

  @Override
  public int hashCode() {
    return 31 * localPart.hashCode() + domain.hashCode();
  }

  @Override
  public String toString() {
    return getAddress();
  }
}
