// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.api;

import java.util.Arrays;

public enum AuthType {

  NONE(null, "None"), BASIC("basic", "Basic"), JWT("jwt", "JWT"), CUSTOM("custom", "Custom Auth");

  AuthType(String attributeName, String uiLabel) {
    this.attributeName = attributeName;
    this.uiLabel = uiLabel;
  }

  private final String attributeName;
  private final String uiLabel;

  public String getAttributeName() {
    return attributeName;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public static AuthType getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(NONE);
  }

}
