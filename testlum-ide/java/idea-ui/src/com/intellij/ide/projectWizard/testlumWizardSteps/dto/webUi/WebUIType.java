// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;

import javax.swing.*;
import java.util.Arrays;

public enum WebUIType implements UiSelectable {
  CHROME("chrome", "Chrome", AllIcons.Testlum.BigTags.Chrome),
  FIREFOX("firefox", "Firefox", AllIcons.Testlum.BigTags.Firefox),
  EDGE("edge", "Edge", AllIcons.Testlum.BigTags.Edge),
  SAFARI("safari", "Safari", AllIcons.Testlum.BigTags.Safari);

  private final String tagName;
  private final String uiLabel;
  private final Icon icon;

  private WebUIType(String tagName, String uiLabel, Icon icon) {
    this.tagName = tagName;
    this.uiLabel = uiLabel;
    this.icon = icon;
  }

  public String getTagName() {
    return tagName;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public Icon getIcon() {
    return icon;
  }

  public static WebUIType getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(CHROME);
  }
}
