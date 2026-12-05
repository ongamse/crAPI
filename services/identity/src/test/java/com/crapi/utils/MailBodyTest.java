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
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

public class MailBodyTest {

  @Test
  public void changeMailBodyEscapesAttackerControlledValues() {
    ChangeEmailForm form = new ChangeEmailForm();
    form.setOld_email("a@b.com<script>alert(1)</script>");
    form.setNew_email("c@d.com<img src=x onerror=alert(1)>");
    form.setToken("tok<b>");
    String body = MailBody.changeMailBody(form);
    Assertions.assertFalse(body.contains("<script>"));
    Assertions.assertFalse(body.contains("<img src=x"));
    Assertions.assertTrue(body.contains("&lt;script&gt;"));
    Assertions.assertTrue(body.contains("tok&lt;b&gt;"));
  }
}
