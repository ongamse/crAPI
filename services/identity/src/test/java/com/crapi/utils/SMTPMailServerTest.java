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

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class SMTPMailServerTest {

  @Test
  public void parseRecipientsAcceptsValidAddress() throws Exception {
    InternetAddress[] result = SMTPMailServer.parseRecipients("user@example.com");
    Assertions.assertEquals(1, result.length);
    Assertions.assertEquals("user@example.com", result[0].getAddress());
  }

  @Test
  public void parseRecipientsRejectsHeaderInjection() {
    Assertions.assertThrows(
        AddressException.class,
        () -> SMTPMailServer.parseRecipients("user@example.com\r\nBcc: evil@example.com"));
    Assertions.assertThrows(
        AddressException.class, () -> SMTPMailServer.parseRecipients("user@example.com\nBcc: x"));
  }

  @Test
  public void parseRecipientsRejectsEmptyOrNull() {
    Assertions.assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipients(null));
    Assertions.assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipients("  "));
  }

  @Test
  public void sanitizeHeaderValueStripsCrLf() {
    Assertions.assertEquals(
        "HelloBcc: evil@example.com",
        SMTPMailServer.sanitizeHeaderValue("Hello\r\nBcc: evil@example.com"));
    Assertions.assertEquals("", SMTPMailServer.sanitizeHeaderValue(null));
  }

  @Test
  public void sanitizeBodyKeepsLineBreaksDropsOtherControls() {
    Assertions.assertEquals("a\r\nb\tc", SMTPMailServer.sanitizeBody("a\r\nb\tc\u0000"));
  }
}
