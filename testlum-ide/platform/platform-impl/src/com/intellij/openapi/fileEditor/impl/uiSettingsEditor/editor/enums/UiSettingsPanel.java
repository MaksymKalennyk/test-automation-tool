// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.enums;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;

import javax.swing.*;

public enum UiSettingsPanel implements UiTagSelectable {
  WEB_CONFIG_TAB(TestlumConfigurationUiLabelsBundle.message("ui-settings.webconfig"), "web"),
  MOBILE_CONFIG_TAB(TestlumConfigurationUiLabelsBundle.message("ui-settings.tab.title.mobilebrowser"), "mobile"),
  NATIVE_CONFIG_TAB(TestlumConfigurationUiLabelsBundle.message("ui-settings.native"), "native"),
  BROWSERSTACK_LOGIN_TAB(TestlumConfigurationUiLabelsBundle.message("ui-settings.browserstack-login"), "browserStackLogin"),
  BROWSERS_PANEL(TestlumConfigurationUiLabelsBundle.message("ui-settings.webconfig.browsers"), "browsers");

  private final String uiLabel;
  private final String configXmlTagName;

  UiSettingsPanel(String uiLabel, String configXmlTagName) {
    this.uiLabel = uiLabel;
    this.configXmlTagName = configXmlTagName;
  }

  @Override
  public String getUiLabel() {
    return uiLabel;
  }

  @Override
  public String getIntegrationXmlName() {
    return "";
  }

  @Override
  public String getConfigXmlName() {
    return configXmlTagName;
  }

  @Override
  public String[] getScenarioTagNames() {
    return new String[0];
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
    return switch (this) {
      case WEB_CONFIG_TAB -> "BROWSER";
      case MOBILE_CONFIG_TAB -> "MOBILE_BROWSER";
      case NATIVE_CONFIG_TAB -> "NATIVE";
      default -> "";
    };
  }

  public static UiSettingsPanel fromXmlTagName(String xmlTagName) {
    for (UiSettingsPanel tab : values()) {
      if (tab.configXmlTagName.equals(xmlTagName)) {
        return tab;
      }
    }
    throw new IllegalArgumentException("Unknown configXmlTagName: " + xmlTagName);
  }

  public static UiSettingsPanel fromUiLabel(String uiLabel) {
    for (UiSettingsPanel tab : values()) {
      if (tab.uiLabel.equals(uiLabel)) {
        return tab;
      }
    }
    throw new IllegalArgumentException("Unknown uiLabel: " + uiLabel);
  }
}
