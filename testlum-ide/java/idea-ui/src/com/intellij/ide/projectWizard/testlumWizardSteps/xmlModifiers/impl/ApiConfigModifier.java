// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.api.ApiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.api.ApiType;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.api.AuthType;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.FormDataConsumer;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.XmlElementConsumer;
import com.intellij.openapi.util.text.Strings;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.List;

public class ApiConfigModifier extends AbstractConfigModifier {

  private final List<XmlElementConsumer<ApiFormData>> xmlCommonTagsConsumers = List.of(
    (config, node, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isEnabled()), node),
    (config, node, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.alias"), config.getAlias(), node),
    (config, node, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.url"), config.getBaseUrl(), node)
  );

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    configCollector.getApiConfigs().forEach(apiConfig -> {
      Node apisNode = getExistingParentNode(document, apiConfig.getApiType().getTagName());
      Node newNode = document.createElement(TestlumNodeNamesBundle.message("node.integration.api"));
      apisNode.appendChild(newNode);
      xmlCommonTagsConsumers.forEach(c -> c.consume(apiConfig, newNode, document));

      List<FormDataConsumer<Document, Node, ApiFormData>> configHandlers = List.of(
        this::addHttpConfigTags,
        this::addWebsocketConfigTags
      );
      configHandlers.forEach(tagHandler -> tagHandler.consume(document, newNode, apiConfig));
    });
  }

  private void addHttpConfigTags(Document document, Node apiNode, ApiFormData config) {
    if (config.getApiType() != ApiType.HTTP) return;
    if (config.getAuthType() != AuthType.NONE) {
      Node authNode = createEmptyNode(TestlumNodeNamesBundle.message("node.auth"), apiNode, document);
      createAttribute(TestlumAttributeNamesBundle.message("attribute.autoLogout"), String.valueOf(config.getAuthData().isAutoLogout()), authNode);
      createAttribute(TestlumAttributeNamesBundle.message("attribute.authStrategy"), config.getAuthType().getAttributeName(), authNode);
      if (Strings.isNotEmpty(config.getAuthData().getTokenName())) {
        createAttribute(TestlumAttributeNamesBundle.message("attribute.tokenName"), config.getAuthData().getTokenName(), authNode);
      } else if (Strings.isNotEmpty(config.getAuthData().getAuthCustomClassName())) {
        createAttribute(TestlumAttributeNamesBundle.message("attribute.authCustomClassName"), config.getAuthData().getAuthCustomClassName(), authNode);
      }
    }
  }

  private void addWebsocketConfigTags(Document document, Node webSocketNode, ApiFormData config) {
    if (config.getApiType() != ApiType.WEBSOCKET) return;
    if (config.getProtocol() != null) {
      createAttribute(TestlumAttributeNamesBundle.message("attribute.protocol"), config.getProtocol().getAttributeName(), webSocketNode);
    }
  }
}
