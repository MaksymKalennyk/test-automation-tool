// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.util.Arrays;

public enum QueueTag implements UiTagSelectable {

  KAFKA("Kafka", "kafkaIntegration", "kafka", AllIcons.Testlum.BigTags.Kafka, "kafka"),
  RABBIT_MQ("RabbitMQ", "rabbitmqIntegration", "rabbitmq", AllIcons.Testlum.BigTags.Rabbitmq, "rabbit"),
  SQS("SQS", "sqsIntegration", "sqs", AllIcons.Testlum.BigTags.Sqs, "sqs");

  private final String uiLabel;
  private final String integrationXmlTagName;
  private final String configXmlTagName;
  private final String[] scenarioTagNames;
  private final Icon icon;

  QueueTag(String uiLabel, String integrationXmlTagName, String configXmlTagName, Icon icon,  String... scenarioTagNames) {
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
      case KAFKA -> new XmlTagOrderStrategy(Arrays.asList(
        "bootstrapAddress", "autoOffsetReset", "maxPollRecords", "maxPollIntervalMs", "clientId", "groupId", "autoCommitTimeout"
      ));
      case RABBIT_MQ -> new XmlTagOrderStrategy(Arrays.asList(
        "host", "port", "username", "password", "apiPort", "virtualHost", "enabledMetrics"
      ));
      case SQS -> new XmlTagOrderStrategy(Arrays.asList(
        "region", "endpoint", "accessKeyId", "secretAccessKey"
      ));
    };
  }

  @Override
  public String getDefaultAliasPrefix() {
    return "QUEUE";
  }

  public static QueueTag getTagByConfigXmlName(String configXmlName) {
    return ContainerUtil.find(values(), tag -> tag.getConfigXmlName().equals(configXmlName));
  }
}
