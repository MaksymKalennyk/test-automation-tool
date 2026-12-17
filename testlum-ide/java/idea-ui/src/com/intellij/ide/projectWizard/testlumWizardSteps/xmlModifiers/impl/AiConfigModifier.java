// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.ai.AiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.XmlElementConsumer;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.List;

public final class AiConfigModifier extends AbstractConfigModifier {

  private final List<XmlElementConsumer<AiFormData>> xmlTagsConsumer = List.of(
    (config, aiNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isEnabled()), aiNode),
    (config, aiNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.alias"), config.getAlias(), aiNode),
    (config, aiNode, document) -> createNode(TestlumNodeNamesBundle.message("node.apiKey"), config.getApiKey(), aiNode, document),
    (config, aiNode, document) -> createNode(TestlumNodeNamesBundle.message("node.modelName"), config.getModelName(), aiNode, document),
    (config, aiNode, document) -> createNode(TestlumNodeNamesBundle.message("node.baseUrl"), config.getBaseUrl(), aiNode, document)
  );

  @Override
  public void apply(final Document document, final ConfigCollector configCollector) {
    configCollector.getAiConfigs().forEach(aiConfig -> {
      Node aiToolNode = getExistingParentNode(document, aiConfig.getAiTool().getTagName());
      Node newNode = document.createElement(aiConfig.getAiTool().getConfigTagName());
      aiToolNode.appendChild(newNode);
      xmlTagsConsumer.forEach(c -> c.consume(aiConfig, newNode, document));
    });
  }
}
