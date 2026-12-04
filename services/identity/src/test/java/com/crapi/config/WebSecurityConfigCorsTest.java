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

package com.crapi.config;

import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class WebSecurityConfigCorsTest {

  @Test
  public void emptyOrNullMeansNoOrigins() {
    Assertions.assertEquals(Collections.emptyList(), WebSecurityConfig.parseAllowedOrigins(null));
    Assertions.assertEquals(Collections.emptyList(), WebSecurityConfig.parseAllowedOrigins(" "));
  }

  @Test
  public void wildcardsAreDropped() {
    Assertions.assertEquals(Collections.emptyList(), WebSecurityConfig.parseAllowedOrigins("*"));
    Assertions.assertEquals(
        Arrays.asList("https://app.example.com"),
        WebSecurityConfig.parseAllowedOrigins("*, https://app.example.com,https://*.evil.com"));
  }

  @Test
  public void explicitOriginsAreTrimmed() {
    Assertions.assertEquals(
        Arrays.asList("https://a.example.com", "http://localhost:8888"),
        WebSecurityConfig.parseAllowedOrigins(" https://a.example.com , http://localhost:8888 "));
  }
}
