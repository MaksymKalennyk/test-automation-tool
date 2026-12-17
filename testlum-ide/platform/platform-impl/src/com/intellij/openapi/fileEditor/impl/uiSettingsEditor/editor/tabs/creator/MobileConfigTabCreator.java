// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.OrderedXmlInserter;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.DevicePanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.NodeOrderingUtil.WEB_GENERAL_ORDER_STRATEGY;


public class MobileConfigTabCreator {

  private static final OrderedXmlInserter generalConfigurationNodesInserter = new OrderedXmlInserter(WEB_GENERAL_ORDER_STRATEGY);

  public static JBPanel<?> createAppiumCapabilitiesPanel(final Node deviceNode, final TextFieldValidator VALIDATOR) {
    Node appiumCapabilitiesNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.appium"),
                                                                        deviceNode, generalConfigurationNodesInserter);
    Node deviceNameNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.name"), appiumCapabilitiesNode, generalConfigurationNodesInserter);
    Node platformVersionNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.platform-version"), appiumCapabilitiesNode, generalConfigurationNodesInserter);
    Node udidNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.udid"), appiumCapabilitiesNode, generalConfigurationNodesInserter);

    JBPanel<?> deviceNameAndPlatformVersionPanel = DevicePanelCreator.createDeviceNameAndPlatformVersion(deviceNameNode, platformVersionNode, VALIDATOR);
    JComponent udid = UiSettingsFieldUtil.configFieldSized(udidNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.device.udid"), VALIDATOR, ValidationRule.NOT_EMPTY);
    udid.setAlignmentX(Component.LEFT_ALIGNMENT);

    JBPanel<?> appiumCapabilities = new JBPanel<>();
    appiumCapabilities.setLayout(new BoxLayout(appiumCapabilities, BoxLayout.Y_AXIS));
    appiumCapabilities.setMaximumSize(new Dimension(Integer.MAX_VALUE, appiumCapabilities.getPreferredSize().height));
    appiumCapabilities.setBorder(JBUI.Borders.emptyTop(5));

    UiSettingsUIUtil.addComponentWithVerticalStrut(appiumCapabilities, deviceNameAndPlatformVersionPanel, 15);
    appiumCapabilities.add(udid);
    appiumCapabilities.setOpaque(false);
    return UiSettingsUIUtil.createBorderWestWrapper(appiumCapabilities);
  }

  public static JBPanel<?> createBrowserStackCapabilitiesPanel(final Node deviceNode, final TextFieldValidator VALIDATOR) {
    Node browserStackCapabilitiesNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.browserstack"), deviceNode, generalConfigurationNodesInserter);
    Node deviceNameNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.name"), browserStackCapabilitiesNode, generalConfigurationNodesInserter);
    Node platformVersionNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.platform-version"),
                                                                     browserStackCapabilitiesNode, generalConfigurationNodesInserter);

    JBPanel<?> deviceNameAndPlatformVersionPanel = DevicePanelCreator.createDeviceNameAndPlatformVersion(deviceNameNode, platformVersionNode, VALIDATOR);
    return UiSettingsUIUtil.createBorderWestWrapper(deviceNameAndPlatformVersionPanel);
  }
}
