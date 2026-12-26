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
import org.junit.Assert;
import org.junit.Test;

public class SMTPMailServerTest {

  @Test
  public void validRecipientAccepted() throws AddressException {
    InternetAddress[] result = SMTPMailServer.validatedRecipients("user@example.com");
    Assert.assertEquals(1, result.length);
    Assert.assertEquals("user@example.com", result[0].getAddress());
  }

  @Test(expected = IllegalArgumentException.class)
  public void recipientWithLineBreakRejected() throws AddressException {
    SMTPMailServer.validatedRecipients("user@example.com\r\nBcc: attacker@evil.com");
  }

  @Test(expected = AddressException.class)
  public void malformedRecipientRejected() throws AddressException {
    SMTPMailServer.validatedRecipients("not-an-address");
  }

  @Test(expected = IllegalArgumentException.class)
  public void subjectWithLineBreakRejected() {
    SMTPMailServer.requireNoLineBreaks("Hello\nBcc: attacker@evil.com", "subject");
  }

  @Test
  public void plainSubjectAccepted() {
    Assert.assertEquals("crAPI OTP", SMTPMailServer.requireNoLineBreaks("crAPI OTP", "subject"));
  }
}
