// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.ai;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.DEFAULT_ALIAS_VALUE;

public class AiFormData extends FormData {

  private String alias = DEFAULT_ALIAS_VALUE;
  private boolean enabled = true;
  private AiTool aiTool = AiTool.AI;
  private String apiKey;
  private String modelName;
  private String baseUrl;

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public AiTool getAiTool() {
    return aiTool;
  }

  public void setAiTool(AiTool aiTool) {
    this.aiTool = aiTool;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public String getApiKey() {
    return apiKey;
  }

  public void setApiKey(String apiKey) {
    this.apiKey = apiKey;
  }

  public String getModelName() {
    return modelName;
  }

  public void setModelName(String modelName) {
    this.modelName = modelName;
  }

  public String getBaseUrl() {
    return baseUrl;
  }

  public void setBaseUrl(String baseUrl) {
    this.baseUrl = baseUrl;
  }
}
