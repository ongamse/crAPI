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
import com.crapi.model.ChangePhoneForm;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SMTPMailServerTest {

  @Mock private MailConfiguration mailConfiguration;

  @Mock private MailHogConfiguration mailhogConfiguration;

  @InjectMocks private SMTPMailServer smtpMailServer;

  @Test
  public void sendMailRejectsHeaderInjectionInRecipient() {
    smtpMailServer.sendMail("victim@example.com\r\nBcc: attacker@example.com", "body", "subject");
    Mockito.verify(mailConfiguration, Mockito.never()).sendmail();
  }

  @Test
  public void sendMailRejectsMultipleRecipients() {
    smtpMailServer.sendMail("a@example.com,b@example.com", "body", "subject");
    Mockito.verify(mailConfiguration, Mockito.never()).sendmail();
  }

  @Test
  public void sendMailRejectsNullRecipient() {
    smtpMailServer.sendMail(null, "body", "subject");
    Mockito.verify(mailConfiguration, Mockito.never()).sendmail();
  }

  @Test
  public void mailBodyEscapesUserControlledValues() {
    ChangePhoneForm form = new ChangePhoneForm();
    form.setOld_number("<script>alert(1)</script>");
    form.setNew_number("123\r\nBcc: attacker@example.com");
    form.setOtp("<b>1</b>");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<script>"));
    Assertions.assertFalse(body.contains("<b>1</b>"));
    Assertions.assertTrue(body.contains("&lt;script&gt;"));
  }
}
