// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.api;

import java.util.Arrays;

public enum WebSocketProtocol {

  STANDARD("standard", "Standard"), STOMP("stomp", "STOMP");

  private final String attributeName;
  private final String uiLabel;

  WebSocketProtocol(String attributeName, String uiLabel) {
    this.attributeName = attributeName;
    this.uiLabel = uiLabel;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public String getAttributeName() {
    return attributeName;
  }

  @Override
  public String toString() {
    return super.toString();
  }

  public static WebSocketProtocol getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(STANDARD);
  }
}
