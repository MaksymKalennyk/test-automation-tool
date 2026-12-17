// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.CommonUiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

public class MobileFormData extends CommonUiFormData {

  // common fields
  private MobileConnectionType connectionType = MobileConnectionType.APPIUM;
  private String appiumUrl = WizardUiBundle.message("generator.appium.url");

  public MobileConnectionType getConnectionType() {
    return connectionType;
  }

  public void setConnectionType(MobileConnectionType connectionType) {
    this.connectionType = connectionType;
  }

  public String getAppiumUrl() {
    return appiumUrl;
  }

  public void setAppiumUrl(String appiumUrl) {
    this.appiumUrl = appiumUrl;
  }
}
