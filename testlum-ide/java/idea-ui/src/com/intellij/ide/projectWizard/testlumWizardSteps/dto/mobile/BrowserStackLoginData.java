// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;

public class BrowserStackLoginData extends FormData {

  private final BrowserStackLogin browserStackLogin = BrowserStackLogin.BROWSERSTACK;
  private String username;
  private String accessKey;

  public BrowserStackLogin getBrowserStackLogin() {
    return browserStackLogin;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getAccessKey() {
    return accessKey;
  }

  public void setAccessKey(String accessKey) {
    this.accessKey = accessKey;
  }
}
