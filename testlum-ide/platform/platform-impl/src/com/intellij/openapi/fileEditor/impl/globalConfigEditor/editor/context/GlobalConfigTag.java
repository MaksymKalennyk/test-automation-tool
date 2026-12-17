// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;

import javax.swing.*;

public enum GlobalConfigTag implements UiTagSelectable {

  GENERAL_SETTINGS("General Settings", null),
  RUN_SCENARIO_BY_TAG("Run Scenario By Tag", "runScenariosByTag"),
  REPORT("Report", "report"),
  ENVIRONMENT("Environment", "environments"),
  VAULT("Vault", "vault");

  private final String uiLabel;
  private final String configXmlTagName;

  GlobalConfigTag(String uiLabel, String configXmlTagName) {
    this.uiLabel = uiLabel;
    this.configXmlTagName = configXmlTagName;
  }

  @Override
  public String getUiLabel() {
    return uiLabel;
  }

  @Override
  public String getIntegrationXmlName() {
    return null;
  }

  @Override
  public String getConfigXmlName() {
    return configXmlTagName;
  }

  @Override
  public String[] getScenarioTagNames() {
    return null;
  }

  @Override
  public Icon getIcon() {
    return null;
  }

  @Override
  public XmlTagOrderStrategy getStrategy() {
    return null;
  }

  @Override
  public String getDefaultAliasPrefix() {
    return "";
  }
}
