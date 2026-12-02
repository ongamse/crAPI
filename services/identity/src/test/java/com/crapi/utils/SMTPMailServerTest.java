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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.crapi.model.ChangePhoneForm;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.Test;

public class SMTPMailServerTest {

  @Test
  public void validatedRecipients_acceptsValidAddress() throws Exception {
    InternetAddress[] result = SMTPMailServer.validatedRecipients("user@example.com");
    assertEquals(1, result.length);
    assertEquals("user@example.com", result[0].getAddress());
  }

  @Test
  public void validatedRecipients_rejectsHeaderInjection() {
    assertThrows(
        AddressException.class,
        () -> SMTPMailServer.validatedRecipients("user@example.com\r\nBcc: evil@example.com"));
    assertThrows(AddressException.class, () -> SMTPMailServer.validatedRecipients(null));
  }

  @Test
  public void stripControlCharacters_removesCrLf() {
    String cleaned = SMTPMailServer.stripControlCharacters("Subject\r\nBcc: evil@example.com");
    assertFalse(cleaned.contains("\r"));
    assertFalse(cleaned.contains("\n"));
  }

  @Test
  public void changePhoneBody_escapesHtml() {
    ChangePhoneForm form = new ChangePhoneForm();
    form.setOld_number("<script>1</script>");
    form.setNew_number("123");
    form.setOtp("1234");
    String body = MailBody.changeMailBody(form);
    assertFalse(body.contains("<script>"));
  }
}
