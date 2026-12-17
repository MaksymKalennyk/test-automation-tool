// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dto;

import java.util.Map;

public final class LoginServerCallbackDto {

  private String responseBody;
  private Map<String, String> params;

  public LoginServerCallbackDto(String responseBody, Map<String, String> params) {
    this.responseBody = responseBody;
    this.params = params;
  }

  public String getResponseBody() {
    return responseBody;
  }

  public Map<String, String> getParams() {
    return params;
  }
}
