// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;

import javax.swing.*;
import java.util.Arrays;

public enum MessagingTool implements UiSelectable {

  SENDGRID("sendgridIntegration", "sendgrid", "SendGrid", AllIcons.Testlum.BigTags.Sendgrid),
  SES("sesIntegration", "ses", "SES", AllIcons.Testlum.BigTags.Ses),
  SMTP("smtpIntegration", "smtp", "SMTP", AllIcons.Testlum.BigTags.Smtp),
  TWILIO("twilioIntegration", "twilio", "Twilio", AllIcons.Testlum.BigTags.Twilio);

  private final String tagName;
  private final String configTagName;
  private final String uiLabel;
  private final Icon icon;

  MessagingTool(String tagName, String configTagName, String uiLabel, Icon icon) {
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

  public static MessagingTool getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(SENDGRID);
  }
}
