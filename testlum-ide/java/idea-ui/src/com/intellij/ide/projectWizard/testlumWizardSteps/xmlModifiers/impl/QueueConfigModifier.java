// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue.QueueFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue.QueueTool;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.XmlElementConsumer;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.List;
import java.util.Map;

public class QueueConfigModifier extends AbstractConfigModifier {

  private final List<XmlElementConsumer<QueueFormData>> xmlCommonTagsConsumers = List.of(
    (config, node, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isEnabled()), node),
    (config, node, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.alias"), config.getAlias(), node),
    (config, node, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.truncate"), String.valueOf(config.isTruncate()), node)
    );

  private final Map<QueueTool, List<XmlElementConsumer<QueueFormData>>> xmlTypedTagsConsumers = Map.of(
    QueueTool.KAFKA, List.of(
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.bootstrapAddress"), config.getBootstrapAddress(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.autoOffsetReset"), config.getAutoOffsetReset(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.maxPollRecords"), config.getMaxPollRecords(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.maxPollIntervalMs"), config.getMaxPollIntervalMs(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.clientId"), config.getClientId(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.groupId"), config.getGroupId(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.autoCommitTimeout"), config.getAutoCommitTimeout(), node, document)
    ),
    QueueTool.SQS, List.of(
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.region"), config.getRegion(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.endpoint"), config.getEndpoint(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.accessKeyId"), config.getAccessKeyId(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.secretAccessKey"), config.getSecretAccessKey(), node, document)
    ),
    QueueTool.RABBITMQ, List.of(
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.host"), config.getHost(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.port"), config.getPort(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.username"), config.getUsername(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.password"), config.getPassword(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.apiPort"), config.getApiPort(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.virtualHost"), config.getVirtualHost(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.enabledMetrics"), String.valueOf(config.isEnabledMetrics()), node, document)
    )
  );

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    configCollector.getQueueConfigs().forEach(queueConfig -> {
      Node queueNode = getExistingParentNode(document, queueConfig.getQueueTool().getTagName());
      Node newNode = document.createElement(queueConfig.getQueueTool().getConfigTagName());
      queueNode.appendChild(newNode);
      xmlCommonTagsConsumers.forEach(c -> c.consume(queueConfig, newNode, document));
      xmlTypedTagsConsumers.get(queueConfig.getQueueTool()).forEach(c -> c.consume(queueConfig, newNode, document));
    });
  }
}
