// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.util.Collections;
import java.util.List;

public enum ApiTag implements UiTagSelectable {

  HTTP("HTTP", "apis", "api", AllIcons.Testlum.BigTags.Http, "http"),
  GRAPHQL("GraphQL", "graphqlIntegration", "api", AllIcons.Testlum.BigTags.Graphql, "graphql"),
  WEB_SOCKET("Web Socket", "websockets", "api", AllIcons.Testlum.BigTags.Websocket, "websocket");

  private final String uiLabel;
  private final String integrationXmlTagName;
  private final String configXmlTagName;
  private final String[] scenarioTagNames;
  private final Icon icon;

  ApiTag(String uiLabel, String integrationXmlTagName, String configXmlTagName, Icon icon, String ... scenarioTagNames) {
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
      case HTTP -> new XmlTagOrderStrategy(List.of("auth"));
      default -> new XmlTagOrderStrategy(Collections.emptyList());
    };
  }

  @Override
  public String getDefaultAliasPrefix() {
    return "API";
  }

  public static ApiTag getTagByConfigXmlName(String configXmlName) {
    return ContainerUtil.find(values(), tag -> tag.getConfigXmlName().equals(configXmlName));
  }
}
