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
import java.util.Date;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SMTPMailServer {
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
      // Reject header-injection attempts (CR/LF/control chars) before touching the message.
      String safeSubject = sanitizeHeaderValue(subject, "subject");
      String safeBody = sanitizeBody(body);
      InternetAddress[] emails = parseRecipients(sendMail);
      log.info("sendMail  mhogDomain: {}, emails: {}", mhogDomain, emails.length);
      if (mhogDomain != null && !mhogDomain.isEmpty()) {
        if (mailConfiguration.getHost().trim().endsWith(mhogDomain)) {
          log.info(
              "SMTP host matches MailHog host. Using MailHog Configuration for sending emails");
          useMailHog = true;
        }
        for (InternetAddress emailAddress : emails) {
          String email = emailAddress.toString();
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
        log.info("Using Mail Configuration for sending email");
      }

      Message msg = new MimeMessage(session);

      msg.setFrom(new InternetAddress(mailhogConfiguration.getFrom(), false));

      msg.setRecipients(Message.RecipientType.TO, emails);
      msg.setSubject(safeSubject);
      msg.setContent(safeBody, "text/html");
      msg.setSentDate(new Date());

      MimeBodyPart messageBodyPart = new MimeBodyPart();
      messageBodyPart.setContent(safeBody, "text/html");

      Transport.send(msg);
    } catch (IllegalArgumentException | AddressException e) {
      log.warn("Rejected email due to invalid input: {}", e.getMessage());
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /** Parse recipients strictly and make sure each is a valid address without CR/LF/controls. */
  static InternetAddress[] parseRecipients(String recipients) throws AddressException {
    if (recipients == null || recipients.trim().isEmpty()) {
      throw new AddressException("Recipient is empty");
    }
    sanitizeHeaderValue(recipients, "recipient");
    InternetAddress[] parsed = InternetAddress.parse(recipients, true);
    if (parsed.length == 0) {
      throw new AddressException("No valid recipient", recipients);
    }
    for (InternetAddress address : parsed) {
      address.validate();
    }
    return parsed;
  }

  /** Reject values containing CR, LF or any other control character (header injection). */
  static String sanitizeHeaderValue(String value, String name) {
    if (value == null) {
      return null;
    }
    for (int i = 0; i < value.length(); i++) {
      if (Character.isISOControl(value.charAt(i))) {
        throw new IllegalArgumentException("Control characters are not allowed in " + name);
      }
    }
    return value;
  }

  /** Remove control characters from the body, keeping ordinary whitespace (tab, CR, LF). */
  static String sanitizeBody(String body) {
    if (body == null) {
      return null;
    }
    StringBuilder sb = new StringBuilder(body.length());
    for (int i = 0; i < body.length(); i++) {
      char c = body.charAt(i);
      if (!Character.isISOControl(c) || c == '\t' || c == '\r' || c == '\n') {
        sb.append(c);
      }
    }
    return sb.toString();
  }
}
