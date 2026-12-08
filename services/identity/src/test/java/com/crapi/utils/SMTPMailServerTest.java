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
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.Test;

public class SMTPMailServerTest {

  @Test
  public void parseRecipientsAcceptsValidAddress() throws Exception {
    InternetAddress[] result = SMTPMailServer.parseRecipients("user@example.com");
    assertEquals(1, result.length);
    assertEquals("user@example.com", result[0].getAddress());
  }

  @Test
  public void parseRecipientsRejectsLineBreaks() {
    assertThrows(
        AddressException.class,
        () -> SMTPMailServer.parseRecipients("user@example.com\r\nBcc: evil@example.com"));
    assertThrows(
        AddressException.class, () -> SMTPMailServer.parseRecipients("user@example.com\nBcc: x"));
  }

  @Test
  public void parseRecipientsRejectsEmptyAndInvalid() {
    assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipients(""));
    assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipients(null));
    assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipients("not an address"));
  }

  @Test
  public void sanitizeHeaderValueStripsLineBreaks() {
    assertEquals(
        "Subject Bcc: evil@example.com",
        SMTPMailServer.sanitizeHeaderValue("Subject\r\nBcc: evil@example.com"));
    assertEquals("", SMTPMailServer.sanitizeHeaderValue(null));
  }
}
