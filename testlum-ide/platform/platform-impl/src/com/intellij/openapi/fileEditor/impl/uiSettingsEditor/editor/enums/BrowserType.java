// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.enums;

import java.util.Arrays;

public enum BrowserType {
  LOCAL_BROWSER("Local browser", "localBrowser"),
  BROWSER_STACK("Browser stack", "browserStack"),
  REMOTE_BROWSER("Remote browser", "remoteBrowser"),
  BROWSER_IN_DOCKER("Browser in docker", "browserInDocker");

  private final String label;
  private final String nodeName;

  BrowserType(String label, String nodeName) {
    this.label = label;
    this.nodeName = nodeName;
  }

  public String getLabel() {
    return label;
  }

  public String getNodeName() {
    return nodeName;
  }

  public static BrowserType fromLabel(String label) {
    return Arrays.stream(values())
      .filter(browserType -> browserType.getLabel().equals(label))
      .findFirst()
      .orElse(LOCAL_BROWSER);
  }

  public static BrowserType fromNodeName(String nodeName) {
    return Arrays.stream(values())
      .filter(browserType -> browserType.getNodeName().equals(nodeName))
      .findFirst()
      .orElse(LOCAL_BROWSER);
  }
}
