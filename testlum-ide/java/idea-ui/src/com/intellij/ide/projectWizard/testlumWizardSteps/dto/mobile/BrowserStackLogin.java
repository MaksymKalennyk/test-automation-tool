// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;

import javax.swing.*;

public enum BrowserStackLogin implements UiSelectable {
  BROWSERSTACK("browserStackLogin", "BrowserStack Login", AllIcons.Testlum.BigTags.BrowserStack);

  BrowserStackLogin(String tagName, String uiLabel, Icon icon) {
    this.tagName = tagName;
    this.uiLabel = uiLabel;
    this.icon = icon;
  }

  private final String tagName;
  private final String uiLabel;
  private final Icon icon;

  @Override
  public String getTagName() {
    return tagName;
  }

  @Override
  public String getUiLabel() {
    return uiLabel;
  }

  @Override
  public Icon getIcon() {
    return icon;
  }
}
