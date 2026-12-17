// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag;

import java.util.Arrays;

public enum AuthType {

  BASIC("Basic", "basic"),
  JWT("JWT", "jwt"),
  CUSTOM_AUTH("Custom Auth", "custom");

  private final String uiLabel;
  private final String tagName;

  AuthType(String uiLabel, String tagName) {
    this.uiLabel = uiLabel;
    this.tagName = tagName;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public String getTagName() {
    return tagName;
  }

  public static AuthType getByUiLabel(String uiLabel) {
    return Arrays.stream(values())
      .filter(authType -> authType.getUiLabel().equals(uiLabel))
      .findFirst()
      .orElse(BASIC);
  }

  public static AuthType getByTagLabel(String tagName) {
    return Arrays.stream(values())
      .filter(authType -> authType.getTagName().equals(tagName))
      .findFirst()
      .orElse(BASIC);
  }
}
