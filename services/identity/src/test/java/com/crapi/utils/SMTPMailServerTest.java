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
  public void parseRecipientsAcceptsValidAddress() throws AddressException {
    InternetAddress[] result = SMTPMailServer.parseRecipients("user@example.com");
    Assertions.assertEquals(1, result.length);
    Assertions.assertEquals("user@example.com", result[0].getAddress());
  }

  @Test
  public void parseRecipientsRejectsCrLfInjection() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> SMTPMailServer.parseRecipients("user@example.com\r\nBcc: evil@example.com"));
  }

  @Test
  public void parseRecipientsRejectsInvalidAddress() {
    Assertions.assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipients("nope"));
  }

  @Test
  public void sanitizeHeaderValueRejectsControlChars() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> SMTPMailServer.sanitizeHeaderValue("Hi\nBcc: evil@example.com", "subject"));
    Assertions.assertEquals("Hello", SMTPMailServer.sanitizeHeaderValue("Hello", "subject"));
  }

  @Test
  public void sanitizeBodyKeepsWhitespaceAndDropsOtherControls() {
    Assertions.assertEquals("a\r\n\tb", SMTPMailServer.sanitizeBody("a\r\n\t\0b"));
  }
}
