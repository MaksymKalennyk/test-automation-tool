// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile;

import java.util.Arrays;

public enum MobileConnectionType {
  APPIUM("appiumServer", "appiumCapabilities", "Appium"),
  BROWSER_STACK("browserStack", "browserStackCapabilities", "BrowserStack");

  private final String connectionTagName;
  private final String capabilitiesTagName;
  private final String uiLabel;

  MobileConnectionType(String connectionTagName, String capabilitiesTagName, String uiLabel) {
    this.connectionTagName = connectionTagName;
    this.capabilitiesTagName = capabilitiesTagName;
    this.uiLabel = uiLabel;
  }

  public String getConnectionTagName() {
    return connectionTagName;
  }

  public String getCapabilitiesTagName() {
    return capabilitiesTagName;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public static MobileConnectionType getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(APPIUM);
  }
}
