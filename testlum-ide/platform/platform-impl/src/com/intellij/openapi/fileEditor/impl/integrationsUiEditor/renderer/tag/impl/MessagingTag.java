// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.util.Arrays;
import java.util.List;

public enum MessagingTag implements UiTagSelectable {

  SENDGRID("SendGrid", "sendgridIntegration", "sendgrid", AllIcons.Testlum.BigTags.Sendgrid, "sendgrid"),
  SES("SES", "sesIntegration", "ses", AllIcons.Testlum.BigTags.Ses, "ses"),
  SMTP("SMTP", "smtpIntegration", "smtp", AllIcons.Testlum.BigTags.Smtp, "smtp"),
  TWILIO("Twilio", "twilioIntegration", "twilio", AllIcons.Testlum.BigTags.Twilio, "twilio");

  private final String uiLabel;
  private final String integrationXmlTagName;
  private final String configXmlTagName;
  private final String[] scenarioTagNames;
  private final Icon icon;

  MessagingTag(String uiLabel, String integrationXmlTagName, String configXmlTagName, Icon icon, String... scenarioTagNames) {
    this.uiLabel = uiLabel;
    this.integrationXmlTagName = integrationXmlTagName;
    this.configXmlTagName = configXmlTagName;
    this.scenarioTagNames = scenarioTagNames;
    this.icon = icon;
  }

  @Override
  public String getUiLabel() {
    return uiLabel;
  }

  @Override
  public String getIntegrationXmlName() {
    return integrationXmlTagName;
  }

  @Override
  public String getConfigXmlName() {
    return configXmlTagName;
  }

  @Override
  public String[] getScenarioTagNames() {
    return scenarioTagNames;
  }

  @Override
  public Icon getIcon() {
    return icon;
  }

  @Override
  public XmlTagOrderStrategy getStrategy() {
    return switch (this) {
      case SENDGRID -> new XmlTagOrderStrategy(List.of("apiKey"));
      case SES -> new XmlTagOrderStrategy(Arrays.asList(
        "region", "endpoint", "accessKeyId", "secretAccessKey"
      ));
      case SMTP -> new XmlTagOrderStrategy(Arrays.asList(
        "host", "port", "username", "password", "smtpAuth", "smtpStarttlsEnable"
      ));
      case TWILIO -> new XmlTagOrderStrategy(Arrays.asList(
        "accountSid", "authToken", "twilioNumber"
      ));
    };
  }

  @Override
  public String getDefaultAliasPrefix() {
    return "MESSAGING";
  }

  public static MessagingTag getTagByConfigXmlName(String configXmlName) {
    return ContainerUtil.find(values(), tag -> tag.getConfigXmlName().equals(configXmlName));
  }
}
