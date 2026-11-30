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
import lombok.extern.slf4j.Slf4j;

/**
 * Immutable outgoing mail. Instances can only be created through {@link #of}, so the mail sender
 * only ever receives a {@link ValidatedEmailAddress} recipient, a subject that is a constant of
 * {@link MailTemplate}, and a body rebuilt from a fixed allow-list of printable ASCII characters
 * (anything else is emitted as a numeric character reference).
 */
@Slf4j
public final class MailMessage {

  private static final String BODY_CHARS = buildBodyChars();
  private static final String DIGITS = "0123456789";

  private final ValidatedEmailAddress recipient;
  private final MailTemplate template;
  private final String body;

  private MailMessage(ValidatedEmailAddress recipient, MailTemplate template, String body) {
    this.recipient = recipient;
    this.template = template;
    this.body = body;
  }

  /**
   * @param template fixed template; selects the server-side subject
   * @param recipient untrusted recipient address, validated by {@link ValidatedEmailAddress}
   * @param renderedBody HTML body produced by {@link MailBody} (parameters already HTML-escaped)
   * @return the mail, or empty when the recipient is not a valid single address
   */
  public static Optional<MailMessage> of(
      MailTemplate template, String recipient, String renderedBody) {
    Optional<ValidatedEmailAddress> address = ValidatedEmailAddress.parse(recipient);
    if (template == null || address.isEmpty()) {
      log.warn("Mail not sent: invalid recipient address or template");
      return Optional.empty();
    }
    return Optional.of(new MailMessage(address.get(), template, canonicalizeBody(renderedBody)));
  }

  private static String buildBodyChars() {
    StringBuilder sb = new StringBuilder();
    sb.append('\n').append('\r').append('\t');
    for (char c = 0x20; c <= 0x7E; c++) {
      sb.append(c);
    }
    return sb.toString();
  }

  private static String canonicalizeBody(String value) {
    if (value == null) {
      return "";
    }
    StringBuilder sb = new StringBuilder(value.length());
    for (int i = 0; i < value.length(); ) {
      int codePoint = value.codePointAt(i);
      i += Character.charCount(codePoint);
      int idx = codePoint < 0x80 ? BODY_CHARS.indexOf((char) codePoint) : -1;
      if (idx >= 0) {
        sb.append(BODY_CHARS.charAt(idx));
      } else if (codePoint >= 0xA0) {
        sb.append("&#");
        String decimal = Integer.toString(codePoint);
        for (int d = 0; d < decimal.length(); d++) {
          sb.append(DIGITS.charAt(DIGITS.indexOf(decimal.charAt(d))));
        }
        sb.append(';');
      } else {
        sb.append(' ');
      }
    }
    return sb.toString();
  }

  public ValidatedEmailAddress getRecipient() {
    return recipient;
  }

  public MailTemplate getTemplate() {
    return template;
  }

  public String getSubject() {
    return template.getSubject();
  }

  public String getBody() {
    return body;
  }
}
