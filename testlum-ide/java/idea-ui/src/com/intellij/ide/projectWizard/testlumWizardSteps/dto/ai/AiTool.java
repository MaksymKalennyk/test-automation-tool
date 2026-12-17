// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.ai;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;

import javax.swing.*;

public enum AiTool implements UiSelectable {

  AI("aiIntegration", "ai", "AI", AllIcons.Testlum.BigTags.AI);

  private final String tagName;
  private final String configTagName;
  private final String uiLabel;
  private final Icon icon;

  AiTool(String tagName, String configTagName, String uiLabel, Icon icon) {
    this.configTagName = configTagName;
    this.tagName = tagName;
    this.uiLabel = uiLabel;
    this.icon = icon;
  }

  public String getConfigTagName() {
    return configTagName;
  }

  @Override
  public String getTagName() {
    return tagName;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  @Override
  public Icon getIcon() {
    return icon;
  }
}
