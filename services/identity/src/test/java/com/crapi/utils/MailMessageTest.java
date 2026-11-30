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
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class MailMessageTest {

  @Test
  public void validAddressIsAccepted() {
    Optional<MailMessage> mail =
        MailMessage.of(MailTemplate.CHANGE_EMAIL, "new@email.com", "<b>hi</b>");
    Assertions.assertTrue(mail.isPresent());
    Assertions.assertEquals("new@email.com", mail.get().getRecipient().getAddress());
    Assertions.assertEquals("crAPI: Change Email Token", mail.get().getSubject());
    Assertions.assertEquals("<b>hi</b>", mail.get().getBody());
  }

  @Test
  public void headerInjectionAndMultipleRecipientsAreRejected() {
    Assertions.assertFalse(
        MailMessage.of(MailTemplate.OTP, "a@email.com\r\nBcc: evil@x.com", "b").isPresent());
    Assertions.assertFalse(
        MailMessage.of(MailTemplate.OTP, "a@email.com,b@email.com", "b").isPresent());
    Assertions.assertFalse(MailMessage.of(MailTemplate.OTP, "\"a b\"@email.com", "b").isPresent());
    Assertions.assertFalse(MailMessage.of(MailTemplate.OTP, null, "b").isPresent());
    Assertions.assertFalse(MailMessage.of(MailTemplate.OTP, "", "b").isPresent());
  }

  @Test
  public void bodyIsCanonicalizedToPrintableAscii() {
    Optional<MailMessage> mail = MailMessage.of(MailTemplate.OTP, "a@email.com", "x y\u00e9z");
    Assertions.assertTrue(mail.isPresent());
    Assertions.assertEquals("x y&#233;z", mail.get().getBody());
  }
}
