// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.entity;

import com.intellij.util.containers.ContainerUtil;

import java.util.Arrays;

public enum LocatorType {

  XPATH("XPath", "xpath"),
  CSS_SELECTOR("CSS Selector", "cssSelector"),
  CLASS_NAME("Class Name", "className"),
  ID("ID", "id"),
  TEXT("Text", "text");

  private final String uiLabel;
  private final String tagName;

  LocatorType(String uiLabel, String tagName) {
    this.uiLabel = uiLabel;
    this.tagName = tagName;
  }

  public String getUiLabel() {
    return uiLabel;
  }
  public String getTagName() {
    return tagName;
  }

  public static LocatorType findByUiLabel(String uiLabel) {
    return ContainerUtil.find(values(), locatorType -> locatorType.getUiLabel().equals(uiLabel));
  }

  public static LocatorType findByTagName(String tagName) {
    return ContainerUtil.find(values(), locatorType -> locatorType.getTagName().equals(tagName));
  }
}
