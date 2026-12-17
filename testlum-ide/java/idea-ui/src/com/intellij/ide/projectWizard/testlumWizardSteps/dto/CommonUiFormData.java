// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto;

import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

public class CommonUiFormData extends FormData {

  private boolean enabled = true;
  private boolean takeScreenshots = true;
  private int elementAutowait = 5;
  private String baseUrl = WizardUiBundle.message("generator.web.base.url");

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public boolean isTakeScreenshots() {
    return takeScreenshots;
  }

  public void setTakeScreenshots(boolean takeScreenshots) {
    this.takeScreenshots = takeScreenshots;
  }

  public int getElementAutowait() {
    return elementAutowait;
  }

  public void setElementAutowait(int elementAutowait) {
    this.elementAutowait = elementAutowait;
  }

  public String getBaseUrl() {
    return baseUrl;
  }

  public void setBaseUrl(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  @Override
  public String toString() {
    return "CommonUiFormData{" +
           "enabled=" + enabled +
           ", takeScreenshots=" + takeScreenshots +
           ", elementAutowait=" + elementAutowait +
           ", baseUrl='" + baseUrl + '\'' +
           '}';
  }
}
