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
  public void changePhoneMailBodyEscapesUserInput() {
    ChangePhoneForm form = new ChangePhoneForm();
    form.setOld_number("<script>1</script>");
    form.setNew_number("<b>2</b>");
    form.setOtp("1234");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<script>1</script>"));
    Assertions.assertFalse(body.contains("<b>2</b>"));
    Assertions.assertTrue(body.contains("&lt;script&gt;1&lt;/script&gt;"));
    Assertions.assertTrue(body.contains("1234"));
  }

  @Test
  public void changeEmailMailBodyEscapesUserInput() {
    ChangeEmailForm form = new ChangeEmailForm();
    form.setOld_email("a@b.com");
    form.setNew_email("<i>x</i>@b.com");
    form.setToken("tok");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<i>x</i>"));
    Assertions.assertTrue(body.contains("&lt;i&gt;x&lt;/i&gt;@b.com"));
  }
}
