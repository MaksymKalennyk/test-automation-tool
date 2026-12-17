// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.google.common.collect.Lists;
import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws.AwsFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws.AwsTool;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.XmlElementConsumer;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class AwsConfigModifier extends AbstractConfigModifier {

  private final List<XmlElementConsumer<AwsFormData>> xmlCommonTagsConsumers = List.of(
    (config, awsNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isEnabled()), awsNode),
    (config, awsNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.alias"), config.getAlias(), awsNode),
    (config, awsNode, document) -> createNode(TestlumNodeNamesBundle.message("node.region"), config.getRegion(), awsNode, document),
    (config, awsNode, document) -> createNode(TestlumNodeNamesBundle.message("node.endpoint"), config.getEndpoint(), awsNode, document),
    (config, awsNode, document) -> createNode(TestlumNodeNamesBundle.message("node.accessKeyId"), config.getAccessKeyId(), awsNode, document),
    (config, awsNode, document) -> createNode(TestlumNodeNamesBundle.message("node.secretAccessKey"), config.getSecretAccessKey(), awsNode, document)
  );

  private final Map<AwsTool, List<XmlElementConsumer<AwsFormData>>> xmlTypedTagsConsumers = Map.of(
    AwsTool.LAMBDA, Collections.emptyList(),
    AwsTool.S3, List.of(
      (config, awsNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.truncate"), String.valueOf(config.isTruncate()), awsNode)
    )
  );

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    configCollector.getAwsConfigs().forEach(awsConfig -> {
      Node awsToolNode = getExistingParentNode(document, awsConfig.getAwsTool().getTagName());
      Node newNode = document.createElement(awsConfig.getAwsTool().getConfigTagName());
      awsToolNode.appendChild(newNode);
      xmlCommonTagsConsumers.forEach(c -> c.consume(awsConfig, newNode, document));
      xmlTypedTagsConsumers.get(awsConfig.getAwsTool()).forEach(c -> c.consume(awsConfig, newNode, document));
    });
  }
}
