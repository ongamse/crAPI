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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class SMTPMailServerTest {

  @Test
  public void containsControlChars_rejectsCrLfInHeaderValues() {
    assertTrue(SMTPMailServer.containsControlChars("a@b.com\r\nBcc: evil@x.com", false));
    assertTrue(SMTPMailServer.containsControlChars("subject\nBcc: evil@x.com", false));
    assertTrue(SMTPMailServer.containsControlChars("a@b.com\u2028", false));
  }

  @Test
  public void containsControlChars_allowsPlainValues() {
    assertFalse(SMTPMailServer.containsControlChars("user@example.com", false));
    assertFalse(SMTPMailServer.containsControlChars("crAPI: Change Email Token", false));
    assertFalse(SMTPMailServer.containsControlChars(null, false));
  }

  @Test
  public void containsControlChars_bodyAllowsNewlinesButNotOtherControls() {
    assertFalse(SMTPMailServer.containsControlChars("<p>line1\r\n\tline2</p>", true));
    assertTrue(SMTPMailServer.containsControlChars("<p>bad\u0007</p>", true));
  }
}
