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

import com.crapi.model.ChangeEmailForm;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class SMTPMailServerTest {

  @Test
  public void parseRecipientAcceptsSingleAddress() throws AddressException {
    InternetAddress[] result = SMTPMailServer.parseRecipient("user@example.com");
    Assertions.assertEquals(1, result.length);
    Assertions.assertEquals("user@example.com", result[0].getAddress());
  }

  @Test
  public void parseRecipientRejectsCrLf() {
    Assertions.assertThrows(
        AddressException.class,
        () -> SMTPMailServer.parseRecipient("user@example.com\r\nBcc: evil@example.com"));
  }

  @Test
  public void parseRecipientRejectsMultipleAddresses() {
    Assertions.assertThrows(
        AddressException.class,
        () -> SMTPMailServer.parseRecipient("user@example.com,evil@example.com"));
  }

  @Test
  public void parseRecipientRejectsEmpty() {
    Assertions.assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipient(" "));
    Assertions.assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipient(null));
  }

  @Test
  public void sanitizeHeaderValueStripsLineBreaks() {
    Assertions.assertEquals(
        "Hello Bcc: evil@example.com",
        SMTPMailServer.sanitizeHeaderValue("Hello\r\nBcc: evil@example.com"));
  }

  @Test
  public void changeMailBodyEscapesHtml() {
    ChangeEmailForm form = new ChangeEmailForm();
    form.setOld_email("a@example.com");
    form.setNew_email("<script>alert(1)</script>@example.com");
    form.setToken("tok");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<script>"));
    Assertions.assertTrue(body.contains("&lt;script&gt;"));
  }
}
