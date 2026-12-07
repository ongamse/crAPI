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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MailBodyTest {

  @Test
  public void changeMailBodyEscapesHtml() {
    ChangeEmailForm form = new ChangeEmailForm();
    form.setOld_email("old@example.com");
    form.setNew_email("<script>alert(1)</script>@example.com");
    form.setToken("<b>tok</b>");

    String body = MailBody.changeMailBody(form);

    Assertions.assertFalse(body.contains("<script>"));
    Assertions.assertFalse(body.contains("<b>tok</b>"));
    Assertions.assertTrue(body.contains("&lt;script&gt;"));
    Assertions.assertTrue(body.contains("old@example.com"));
  }
}
