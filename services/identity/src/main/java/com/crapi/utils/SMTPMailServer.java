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

import com.crapi.config.MailConfiguration;
import com.crapi.config.MailHogConfiguration;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SMTPMailServer {
  /** Strict addr-spec: no quoted strings, comments, display names, whitespace or control chars. */
  private static final Pattern EMAIL_PATTERN =
      Pattern.compile(
          "^([A-Za-z0-9._%+\\-]{1,64})@([A-Za-z0-9](?:[A-Za-z0-9.\\-]{0,253})\\.[A-Za-z]{2,63})$");

  @Autowired MailConfiguration mailConfiguration;

  @Autowired MailHogConfiguration mailhogConfiguration;

  /**
   * @param sendMail
   * @param body
   * @param subject send mail to given email with dynamic subject and body
   */
  public void sendMail(String sendMail, String body, String subject) {
    String mhogDomain = mailhogConfiguration.getDomain();
    Session session = mailhogConfiguration.sendmail();
    boolean useMailHog = false;
    try {
      log.info("sendMail  mhogDomain: {}, emails: {}", mhogDomain, sendMail);
      InternetAddress[] emails = parseAndValidateRecipients(sendMail);
      if (mhogDomain != null && !mhogDomain.isEmpty()) {
        if (mailConfiguration.getHost().trim().endsWith(mhogDomain)) {
          log.info(
              "SMTP host matches MailHog host. Using MailHog Configuration for sending emails");
          useMailHog = true;
        }
        for (InternetAddress emailAddress : emails) {
          String email = emailAddress.getAddress();
          String domain = email.substring(email.indexOf("@") + 1).trim();
          log.debug("sendMail  mhogDomain: {}, email: {}, domain: {}", mhogDomain, email, domain);
          if (mhogDomain.trim().equals(domain)) {
            log.info("Using MailHog Configuration for sending email for domain: " + domain);
            useMailHog = true;
          }
        }
      }
      if (!useMailHog) {
        session = mailConfiguration.sendmail();
        log.info("Using Mail Configuration for sending email: " + sendMail);
      }

      Message msg = new MimeMessage(session);

      msg.setFrom(new InternetAddress(mailhogConfiguration.getFrom(), false));

      msg.setRecipients(Message.RecipientType.TO, emails);
      msg.setSubject(stripControlCharacters(subject));
      String safeBody = body == null ? "" : body;
      msg.setContent(safeBody, "text/html");
      msg.setSentDate(new Date());

      MimeBodyPart messageBodyPart = new MimeBodyPart();
      messageBodyPart.setContent(safeBody, "text/html");

      Transport.send(msg);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * Validates the recipient list: rejects CR/LF and other control characters (mail header
   * injection) and requires every parsed address to be syntactically valid.
   *
   * @param recipients comma separated recipient addresses
   * @return parsed and validated addresses
   * @throws AddressException if the recipients are empty, contain control characters or are
   *     invalid
   */
  private static InternetAddress[] parseAndValidateRecipients(String recipients)
      throws AddressException {
    if (recipients == null || recipients.trim().isEmpty() || hasControlCharacters(recipients)) {
      throw new AddressException("Invalid recipient address");
    }
    String[] parts = recipients.split(",");
    List<InternetAddress> addresses = new ArrayList<>();
    for (String part : parts) {
      Matcher matcher = EMAIL_PATTERN.matcher(part.trim());
      if (!matcher.matches()) {
        throw new AddressException("Invalid recipient address");
      }
      // Rebuild the address from the individually validated local and domain parts so that
      // nothing but a plain addr-spec can reach the message headers.
      InternetAddress rebuilt =
          new InternetAddress(matcher.group(1) + "@" + matcher.group(2), true);
      rebuilt.validate();
      addresses.add(rebuilt);
    }
    return addresses.toArray(new InternetAddress[0]);
  }

  private static boolean hasControlCharacters(String value) {
    for (int i = 0; i < value.length(); i++) {
      if (Character.isISOControl(value.charAt(i))) {
        return true;
      }
    }
    return false;
  }

  /** Removes CR/LF and other control characters from a value used in a mail header. */
  private static String stripControlCharacters(String value) {
    if (value == null) {
      return null;
    }
    return value.replaceAll("\\p{Cntrl}", " ").trim();
  }
}
