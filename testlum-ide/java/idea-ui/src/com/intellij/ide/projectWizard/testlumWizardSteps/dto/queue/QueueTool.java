// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;

import javax.swing.*;
import java.util.Arrays;

public enum QueueTool implements UiSelectable {

  KAFKA("kafkaIntegration", "kafka", "Kafka", AllIcons.Testlum.BigTags.Kafka),
  RABBITMQ("rabbitmqIntegration", "rabbitmq", "RabbitMQ", AllIcons.Testlum.BigTags.Rabbitmq),
  SQS("sqsIntegration", "sqs", "SQS", AllIcons.Testlum.BigTags.Sqs);

  private final String tagName;
  private final String configTagName;
  private final String uiLabel;
  private final Icon icon;

  QueueTool(String tagName, String configTagName, String uiLabel, Icon icon) {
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

  public static QueueTool getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(KAFKA);
  }

}
