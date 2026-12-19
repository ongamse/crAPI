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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class SMTPMailServerTest {

  @Test
  public void parseRecipientsValid() throws AddressException {
    InternetAddress[] parsed = SMTPMailServer.parseRecipients("user@example.com");
    Assertions.assertEquals(1, parsed.length);
    Assertions.assertEquals("user@example.com", parsed[0].getAddress());
  }

  @Test
  public void parseRecipientsRejectsCrLfInjection() {
    Assertions.assertThrows(
        RuntimeException.class,
        () -> SMTPMailServer.parseRecipients("user@example.com\r\nBcc: evil@example.com"));
  }

  @Test
  public void parseRecipientsRejectsEmpty() {
    Assertions.assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipients(" "));
    Assertions.assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipients(null));
  }

  @Test
  public void parseRecipientsRejectsInvalidSyntax() {
    Assertions.assertThrows(AddressException.class, () -> SMTPMailServer.parseRecipients("a@@b"));
  }

  @Test
  public void sanitizeHeaderValueRejectsCrLf() {
    Assertions.assertEquals("Welcome", SMTPMailServer.sanitizeHeaderValue("Welcome"));
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> SMTPMailServer.sanitizeHeaderValue("Hi\r\nBcc: evil@example.com"));
  }

  @Test
  public void sanitizeBodyStripsControlCharsButKeepsLineBreaks() {
    Assertions.assertEquals("a\r\nb\tc", SMTPMailServer.sanitizeBody("a\r\nb\u0001\tc"));
  }
}
