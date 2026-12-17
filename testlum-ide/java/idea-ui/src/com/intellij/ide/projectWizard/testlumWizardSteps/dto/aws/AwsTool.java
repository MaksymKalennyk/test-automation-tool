// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;

import javax.swing.*;
import java.util.Arrays;

public enum AwsTool implements UiSelectable {

  LAMBDA("lambdaIntegration", "lambda", "Lambda", AllIcons.Testlum.BigTags.Lambda),
  S3("s3Integration", "s3", "S3", AllIcons.Testlum.BigTags.S3);

  private final String tagName;
  private final String configTagName;
  private final String uiLabel;
  private final Icon icon;

  AwsTool(String tagName, String configTagName, String uiLabel, Icon icon) {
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

  public static AwsTool getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(LAMBDA);
  }
}
