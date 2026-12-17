// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.api;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.DEFAULT_ALIAS_VALUE;

public class ApiFormData extends FormData {

  private String alias = DEFAULT_ALIAS_VALUE;
  private boolean enabled = true;
  private String baseUrl = WizardUiBundle.message("generator.api.base.url");
  private WebSocketProtocol protocol = WebSocketProtocol.STANDARD;
  private AuthType authType = AuthType.NONE;
  private ApiType apiType = ApiType.HTTP;
  private AuthFormData authData = new AuthFormData();

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public String getBaseUrl() {
    return baseUrl;
  }

  public void setBaseUrl(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  public WebSocketProtocol getProtocol() {
    return protocol;
  }

  public void setProtocol(WebSocketProtocol protocol) {
    this.protocol = protocol;
  }

  public AuthType getAuthType() {
    return authType;
  }

  public void setAuthType(AuthType authType) {
    this.authType = authType;
  }

  public ApiType getApiType() {
    return apiType;
  }

  public void setApiType(ApiType apiType) {
    this.apiType = apiType;
  }

  public AuthFormData getAuthData() {
    return authData;
  }

  public void setAuthData(AuthFormData authData) {
    this.authData = authData;
  }

  @Override
  public String toString() {
    return "ApiFormData{" +
           "alias='" + alias + '\'' +
           ", enabled=" + enabled +
           ", baseUrl='" + baseUrl + '\'' +
           ", protocol='" + protocol + '\'' +
           ", authType=" + authType +
           ", apiType=" + apiType +
           ", authData=" + authData +
           '}';
  }
}
