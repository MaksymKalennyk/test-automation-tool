// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.searching.SearchingFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.searching.SearchingTool;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.XmlElementConsumer;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.List;
import java.util.Map;

public class SearchingConfigModifier extends AbstractConfigModifier {

  private final List<XmlElementConsumer<SearchingFormData>> xmlCommonTagsConsumers = List.of(
    (config, searchingNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isEnabled()), searchingNode),
    (config, searchingNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.alias"), config.getAlias(), searchingNode),
    (config, searchingNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.truncate"), String.valueOf(config.isTruncate()), searchingNode)
  );

  private final Map<SearchingTool, List<XmlElementConsumer<SearchingFormData>>> xmlTypedTagsConsumers = Map.of(
    SearchingTool.ELASTICSEARCH, List.of(
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.host"), config.getHost(), searchingNode, document),
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.port"), config.getPort(), searchingNode, document),
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.scheme"), config.getSchema(), searchingNode, document),
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.connectionTimeout"), config.getConnectionTimeout(), searchingNode, document),
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.socketTimeout"), config.getSocketTimeout(), searchingNode, document),
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.signer"), String.valueOf(config.isSigner()), searchingNode, document),
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.serviceName"), config.getServiceName(), searchingNode, document),
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.region"), config.getRegion(), searchingNode, document),
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.username"), config.getUsername(), searchingNode, document),
      (config, searchingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.password"), config.getPassword(), searchingNode, document)
    )
  );

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    configCollector.getSearchingConfigs().forEach(searchingConfig -> {
      Node searchingNode = getExistingParentNode(document, searchingConfig.getSearchingTool().getTagName());
      Node newNode = document.createElement(searchingConfig.getSearchingTool().getConfigTagName());
      searchingNode.appendChild(newNode);
      xmlCommonTagsConsumers.forEach(c -> c.consume(searchingConfig, newNode, document));
      xmlTypedTagsConsumers.get(searchingConfig.getSearchingTool()).forEach(c -> c.consume(searchingConfig, newNode, document));
    });
  }
}
