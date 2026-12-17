// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;

import java.util.List;

public final class NodeOrderingUtil {

  public static final XmlTagOrderStrategy CONFIG_NODES_ORDER_STRATEGY = new XmlTagOrderStrategy(List.of(
    TestlumConfigurationTagNamesBundle.message("ui-settings.web"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.mobilebrowser"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.native"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login")
  ));

  public static final XmlTagOrderStrategy WEB_GENERAL_ORDER_STRATEGY = new XmlTagOrderStrategy(List.of(
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.take-screenshots"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.element-autowait"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.base-url"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.autoHealing"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.settings"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.connection"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.devices"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.type"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.appium"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.browserstack"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.arguments.chrome"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.arguments.firefox"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.arguments.edge")
  ));

  public static final XmlTagOrderStrategy NATIVE_CAPABILITIES_ORDER_STRATEGY = new XmlTagOrderStrategy(List.of(
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.name"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.platform-version"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.udid"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app.package"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app.activity"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.google-play-login"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.email"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.password")
  ));

}
