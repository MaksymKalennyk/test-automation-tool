// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.api;

public class AuthFormData {

  private boolean autoLogout;
  private String tokenName;
  private String authCustomClassName;

  public boolean isAutoLogout() {
    return autoLogout;
  }

  public void setAutoLogout(boolean autoLogout) {
    this.autoLogout = autoLogout;
  }

  public String getTokenName() {
    return tokenName;
  }

  public void setTokenName(String tokenName) {
    this.tokenName = tokenName;
  }

  public String getAuthCustomClassName() {
    return authCustomClassName;
  }

  public void setAuthCustomClassName(String authCustomClassName) {
    this.authCustomClassName = authCustomClassName;
  }

  @Override
  public String toString() {
    return "AuthFormData{" +
           "autoLogout=" + autoLogout +
           ", tokenName='" + tokenName + '\'' +
           ", authCustomClassName='" + authCustomClassName + '\'' +
           '}';
  }
}
