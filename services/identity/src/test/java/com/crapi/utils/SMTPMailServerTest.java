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
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.Silent.class)
public class SMTPMailServerTest {

  @InjectMocks private SMTPMailServer smtpMailServer;

  @Mock private MailConfiguration mailConfiguration;
  @Mock private MailHogConfiguration mailhogConfiguration;

  @Test
  public void containsControlCharsDetectsCrLf() {
    Assertions.assertTrue(SMTPMailServer.containsControlChars("a@b.com\r\nBcc: x@y.com"));
    Assertions.assertTrue(SMTPMailServer.containsControlChars("subject\nBcc: x@y.com"));
    Assertions.assertTrue(SMTPMailServer.containsControlChars("a\tb"));
    Assertions.assertFalse(SMTPMailServer.containsControlChars("a@b.com"));
    Assertions.assertFalse(SMTPMailServer.containsControlChars(null));
  }

  @Test
  public void sendMailRejectsHeaderInjectionInRecipient() {
    smtpMailServer.sendMail("victim@example.com\r\nBcc: attacker@example.com", "body", "subject");
    Mockito.verify(mailConfiguration, Mockito.never()).sendmail();
  }

  @Test
  public void sendMailRejectsHeaderInjectionInSubject() {
    smtpMailServer.sendMail("victim@example.com", "body", "hi\r\nBcc: attacker@example.com");
    Mockito.verify(mailConfiguration, Mockito.never()).sendmail();
  }

  @Test
  public void sendMailRejectsInvalidRecipient() {
    smtpMailServer.sendMail("not-an-address", "body", "subject");
    Mockito.verify(mailConfiguration, Mockito.never()).sendmail();
  }
}
