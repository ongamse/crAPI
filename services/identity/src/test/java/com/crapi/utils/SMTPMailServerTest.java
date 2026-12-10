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

import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class SMTPMailServerTest {

  @Test
  public void requireNoControlCharsAllowsPlainText() {
    Assertions.assertEquals(
        "Hello crAPI", SMTPMailServer.requireNoControlChars("Hello crAPI", "subject"));
    Assertions.assertNull(SMTPMailServer.requireNoControlChars(null, "subject"));
  }

  @Test
  public void requireNoControlCharsRejectsCrLf() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> SMTPMailServer.requireNoControlChars("hi\r\nBcc: evil@example.com", "subject"));
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> SMTPMailServer.requireNoControlChars("a@b.com\nBcc: c@d.com", "recipient"));
  }

  @Test
  public void stripControlCharsKeepsFormattingWhitespace() {
    Assertions.assertEquals(
        "line1\r\n\tline2", SMTPMailServer.stripControlChars("line1\r\n\tline2"));
  }
}
