// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;

import javax.swing.*;
import java.util.Arrays;

public enum SearchingTag implements UiTagSelectable {

  ELASTIC("ElasticSearch", "elasticsearchIntegration", "elasticsearch", AllIcons.Testlum.BigTags.Elasticsearch, "elasticsearch");

  private final String uiLabel;
  private final String integrationXmlTagName;
  private final String configXmlTagName;
  private final String[] scenarioTagNames;
  private final Icon icon;

  SearchingTag(String uiLabel, String integrationXmlTagName, String configXmlTagName, Icon icon,  String... scenarioTagNames) {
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
    return new XmlTagOrderStrategy(Arrays.asList(
      "host", "port", "scheme", "connectionTimeout", "socketTimeout", "signer",
      "serviceName", "region", "username", "password"
    ));
  }

  @Override
  public String getDefaultAliasPrefix() {
    return "ELASTICSEARCH";
  }
}
