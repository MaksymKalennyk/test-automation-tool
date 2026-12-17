// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi;

import java.util.Arrays;

public enum BrowserType {
  LOCAL("localBrowser", "Local browser"),
  REMOTE("remoteBrowser", "Remote browser"),
  DOCKER("browserInDocker", "Browser in Docker"),
  BROWSER_STACK("browserStack", "BrowserStack");

  private final String tagName;
  private final String uiLabel;

  BrowserType(String tagName, String uiLabel) {
    this.tagName = tagName;
    this.uiLabel = uiLabel;
  }

  public String getTagName() {
    return tagName;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public static BrowserType getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(LOCAL);
  }
}
