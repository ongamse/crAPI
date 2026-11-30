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
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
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
   * Sends a pre-validated mail. The recipient is a {@link ValidatedEmailAddress}, the subject is a
   * constant of {@link MailTemplate} and the body was rendered from a fixed template; none of them
   * can be supplied as a raw caller string.
   *
   * @param mail message built through {@link MailMessage#of}
   */
  public void sendMail(MailMessage mail) {
    String mhogDomain = mailhogConfiguration.getDomain();
    Session session = mailhogConfiguration.sendmail();
    boolean useMailHog = false;
    try {
      ValidatedEmailAddress recipient = mail.getRecipient();
      log.info("sendMail  mhogDomain: {}, emails: {}", mhogDomain, recipient.getAddress());
      if (mhogDomain != null && !mhogDomain.isEmpty()) {
        if (mailConfiguration.getHost().trim().endsWith(mhogDomain)) {
          log.info(
              "SMTP host matches MailHog host. Using MailHog Configuration for sending emails");
          useMailHog = true;
        }
        String domain = recipient.getDomain();
        log.debug(
            "sendMail  mhogDomain: {}, email: {}, domain: {}",
            mhogDomain,
            recipient.getAddress(),
            domain);
        if (mhogDomain.trim().equals(domain)) {
          log.info("Using MailHog Configuration for sending email for domain: {}", domain);
          useMailHog = true;
        }
      }
      if (!useMailHog) {
        session = mailConfiguration.sendmail();
        log.info("Using Mail Configuration for sending email: {}", recipient.getAddress());
      }

      Message msg = new MimeMessage(session);

      msg.setFrom(new InternetAddress(mailhogConfiguration.getFrom(), false));

      msg.setRecipients(
          Message.RecipientType.TO,
          new InternetAddress[] {new InternetAddress(recipient.getAddress(), true)});
      msg.setSubject(mail.getSubject());
      msg.setContent(mail.getBody(), "text/html");
      msg.setSentDate(new Date());

      Transport.send(msg);
    } catch (Exception e) {
      log.error("Failed to send mail", e);
    }
  }
}
