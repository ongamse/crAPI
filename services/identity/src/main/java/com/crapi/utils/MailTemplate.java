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

/** Fixed mail templates. The subject of every outgoing mail is a server-side constant. */
public enum MailTemplate {
  SIGNUP_WELCOME("Welcome to crAPI"),
  OTP("crAPI OTP"),
  MFA_UNLOCK("Unlock your account"),
  CHANGE_EMAIL("crAPI: Change Email Token"),
  CHANGE_PHONE("crAPI: Change Phone Number OTP");

  private final String subject;

  MailTemplate(String subject) {
    this.subject = subject;
  }

  public String getSubject() {
    return subject;
  }
}
