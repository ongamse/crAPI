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
import com.crapi.model.ChangePhoneForm;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class MailInjectionTest {

  @Test
  public void containsControlChars_rejectsCrLf() {
    Assertions.assertTrue(SMTPMailServer.containsControlChars("a@b.com\r\nBcc: evil@x.com"));
    Assertions.assertTrue(SMTPMailServer.containsControlChars("subject\ninjected"));
  }

  @Test
  public void containsControlChars_allowsPlainValues() {
    Assertions.assertFalse(SMTPMailServer.containsControlChars("user@example.com"));
    Assertions.assertFalse(SMTPMailServer.containsControlChars("crAPI: Change Email Token"));
    Assertions.assertFalse(SMTPMailServer.containsControlChars(null));
  }

  @Test
  public void changeMailBody_escapesEmailFormValues() {
    ChangeEmailForm form = new ChangeEmailForm();
    form.setOld_email("<script>alert(1)</script>");
    form.setNew_email("a@b.com<img src=x>");
    form.setToken("tok");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<script>"));
    Assertions.assertFalse(body.contains("<img src=x>"));
    Assertions.assertTrue(body.contains("&lt;script&gt;"));
  }

  @Test
  public void changeMailBody_escapesPhoneFormValues() {
    ChangePhoneForm form = new ChangePhoneForm();
    form.setOld_number("<b>1</b>");
    form.setNew_number("<i>2</i>");
    form.setOtp("1234");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<i>2</i>"));
    Assertions.assertTrue(body.contains("&lt;i&gt;2&lt;/i&gt;"));
  }
}
