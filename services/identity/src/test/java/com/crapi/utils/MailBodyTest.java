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

public class MailBodyTest {

  @Test
  public void changeEmailMailBodyAllowListsTokenAndEscapesEmails() {
    ChangeEmailForm form = new ChangeEmailForm();
    form.setOld_email("old@email.com");
    form.setNew_email("<i>n</i>@email.com");
    form.setToken("abC12<script>x</script>");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<script>"));
    Assertions.assertTrue(body.contains("<b>abC12scriptxscript</b>"));
    Assertions.assertTrue(body.contains("&lt;i&gt;n&lt;/i&gt;@email.com"));
  }

  @Test
  public void changePhoneMailBodyEscapesUserInput() {
    ChangePhoneForm form = new ChangePhoneForm();
    form.setOld_number("<b>1</b>");
    form.setNew_number("<script>x</script>");
    form.setOtp("1234");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<script>x</script>"));
    Assertions.assertTrue(body.contains("&lt;script&gt;x&lt;/script&gt;"));
    Assertions.assertTrue(body.contains("&lt;b&gt;1&lt;/b&gt;"));
  }
}
