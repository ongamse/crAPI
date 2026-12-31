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
  public void changePhoneBodyEncodesHtml() {
    ChangePhoneForm form = new ChangePhoneForm();
    form.setOld_number("<script>1</script>");
    form.setNew_number("<b>2</b>");
    form.setOtp("<i>3</i>");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<script>1</script>"));
    Assertions.assertTrue(body.contains("&lt;script&gt;1&lt;/script&gt;"));
    Assertions.assertTrue(body.contains("&lt;b&gt;2&lt;/b&gt;"));
    Assertions.assertTrue(body.contains("&lt;i&gt;3&lt;/i&gt;"));
  }

  @Test
  public void changeEmailBodyEncodesHtml() {
    ChangeEmailForm form = new ChangeEmailForm();
    form.setOld_email("<script>1</script>");
    form.setNew_email("<b>2</b>");
    form.setToken("<i>3</i>");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<script>1</script>"));
    Assertions.assertTrue(body.contains("&lt;script&gt;1&lt;/script&gt;"));
    Assertions.assertTrue(body.contains("&lt;b&gt;2&lt;/b&gt;"));
    Assertions.assertTrue(body.contains("&lt;i&gt;3&lt;/i&gt;"));
  }
}
