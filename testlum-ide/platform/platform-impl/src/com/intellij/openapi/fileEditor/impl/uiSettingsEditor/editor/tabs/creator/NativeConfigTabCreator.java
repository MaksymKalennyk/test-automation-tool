// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.OrderedXmlInserter;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.DevicePanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator.createBoxLayoutYAxisLeftAlignmentPanel;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.NodeOrderingUtil.NATIVE_CAPABILITIES_ORDER_STRATEGY;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.NodeOrderingUtil.WEB_GENERAL_ORDER_STRATEGY;

public class NativeConfigTabCreator {

  private static final OrderedXmlInserter generalNodesInserter = new OrderedXmlInserter(WEB_GENERAL_ORDER_STRATEGY);
  private static final OrderedXmlInserter capabilitiesNodesInserter = new OrderedXmlInserter(NATIVE_CAPABILITIES_ORDER_STRATEGY);

  public static JBPanel<?> createAppiumCapabilitiesPanel(final Node deviceNode, final TextFieldValidator VALIDATOR) {
    Node appiumCapabilitiesNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.appium"), deviceNode, generalNodesInserter);
    Node deviceNameNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.name"), appiumCapabilitiesNode,
                                                                capabilitiesNodesInserter);
    Node platformVersionNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.platform-version"), appiumCapabilitiesNode,
                                                                     capabilitiesNodesInserter);
    Node udidNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.udid"), appiumCapabilitiesNode,
                                                          capabilitiesNodesInserter);

    Node appNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app"), appiumCapabilitiesNode, false);
    String currentConfig = appNode != null
      ? UiSettingsConstants.APPIUM_APP_NAME_KEY
      : UiSettingsConstants.APPIUM_APP_CONFIGS_KEY;

    JBPanel<?> deviceNameAndPlatformVersion = DevicePanelCreator.createDeviceNameAndPlatformVersion(deviceNameNode, platformVersionNode, VALIDATOR);
    JComponent udid = UiSettingsFieldUtil.configFieldSized(udidNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.device.udid"), VALIDATOR, ValidationRule.NOT_EMPTY);
    udid.setAlignmentX(Component.LEFT_ALIGNMENT);

    JBPanel<?> appConfigsPanel = createBoxLayoutYAxisLeftAlignmentPanel();
    appConfigsPanel.setOpaque(false);
    appConfigsPanel.setBorder(JBUI.Borders.emptyTop(5));
    JComponent combo = UiSettingsUIUtil.createAppConfigsComboBox(appiumCapabilitiesNode, appConfigsPanel, currentConfig, VALIDATOR);
    combo.setAlignmentX(Component.LEFT_ALIGNMENT);

    JBPanel<?> appiumCapabilities = new JBPanel<>();
    appiumCapabilities.setLayout(new BoxLayout(appiumCapabilities, BoxLayout.Y_AXIS));
    appiumCapabilities.setMaximumSize(new Dimension(Integer.MAX_VALUE, appiumCapabilities.getPreferredSize().height));
    appiumCapabilities.setBorder(JBUI.Borders.emptyTop(5));

    UiSettingsUIUtil.addComponentWithVerticalStrut(appiumCapabilities, deviceNameAndPlatformVersion, 15);
    UiSettingsUIUtil.addComponentWithVerticalStrut(appiumCapabilities, udid, 20);
    addCurrentAppConfigPanel(currentConfig, appiumCapabilitiesNode, VALIDATOR, appConfigsPanel);
    UiSettingsUIUtil.addComponentWithVerticalStrut(appiumCapabilities, combo);
    appiumCapabilities.add(appConfigsPanel);
    appiumCapabilities.setOpaque(false);
    return UiSettingsUIUtil.createBorderWestWrapper(appiumCapabilities);
  }

  public static JBPanel<?> createBrowserStackCapabilitiesPanel(final Node deviceNode, final TextFieldValidator VALIDATOR) {
    Node browserStackCapabilitiesNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.browserstack"), deviceNode, generalNodesInserter);
    Node deviceNameNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.name"), browserStackCapabilitiesNode,
                                                                capabilitiesNodesInserter);
    Node platformVersionNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.platform-version"), browserStackCapabilitiesNode,
                                                                     capabilitiesNodesInserter);
    Node appNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app"), browserStackCapabilitiesNode,
                                                         capabilitiesNodesInserter);

    Node googlePlayLoginNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.google-play-login"),
                                                                     browserStackCapabilitiesNode, capabilitiesNodesInserter);
    Node emailNode =  UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.email"), googlePlayLoginNode,
                                                            capabilitiesNodesInserter);
    Node passwordNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.password"), googlePlayLoginNode,
                                                              capabilitiesNodesInserter);

    JBPanel<?> deviceNameAndPlatformVersion = DevicePanelCreator.createDeviceNameAndPlatformVersion(deviceNameNode, platformVersionNode, VALIDATOR);
    JComponent app = UiSettingsFieldUtil.configFieldSized(appNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.app"), VALIDATOR, ValidationRule.NOT_EMPTY);
    app.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel googlePlayLogin = UiSettingsUIUtil.boldLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.browserstack.google-play-login"));
    JComponent email =  UiSettingsFieldUtil.configFieldSized(emailNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.browserstack.google-play-login.email"), VALIDATOR, ValidationRule.NOT_EMPTY);
    JComponent password =  UiSettingsFieldUtil.configFieldSized(passwordNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.browserstack.google-play-login.password"), VALIDATOR, ValidationRule.NOT_EMPTY);
    JBPanel<?> googleEmailPassword = PanelCreator.createHorizontalRow(email, password);
    googleEmailPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
    googleEmailPassword.setOpaque(false);

    JBPanel<?> browserStackCapabilities = new JBPanel<>();
    browserStackCapabilities.setLayout(new BoxLayout(browserStackCapabilities, BoxLayout.Y_AXIS));
    browserStackCapabilities.setMaximumSize(new Dimension(Integer.MAX_VALUE, browserStackCapabilities.getPreferredSize().height));

    UiSettingsUIUtil.addComponentWithVerticalStrut(browserStackCapabilities, deviceNameAndPlatformVersion);
    UiSettingsUIUtil.addComponentWithVerticalStrut(browserStackCapabilities, app, 15);
    UiSettingsUIUtil.addComponentWithVerticalStrut(browserStackCapabilities, googlePlayLogin, 10);
    browserStackCapabilities.add(googleEmailPassword);
    browserStackCapabilities.setOpaque(false);
    return UiSettingsUIUtil.createBorderWestWrapper(browserStackCapabilities);
  }

  public static JComponent createAppField(final Node appiumCapabilitiesNode, final TextFieldValidator VALIDATOR) {
    Node appNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app"), appiumCapabilitiesNode,
                                                         capabilitiesNodesInserter);
    return UiSettingsFieldUtil.configFieldSized(appNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.app"), VALIDATOR, ValidationRule.NOT_EMPTY);
  }

  public static JBPanel<?> createAppConfigsField(final Node appiumCapabilitiesNode, final TextFieldValidator VALIDATOR) {
    Node appPackageNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app.package"), appiumCapabilitiesNode,
                                                                capabilitiesNodesInserter);
    Node appActivityNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app.activity"), appiumCapabilitiesNode,
                                                                 capabilitiesNodesInserter);

    JComponent appPackage = UiSettingsFieldUtil.configFieldSized(appPackageNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.app-package"), VALIDATOR, ValidationRule.NOT_EMPTY);
    JComponent appActivity = UiSettingsFieldUtil.configFieldSized(appActivityNode,TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.app-activity"),  VALIDATOR, ValidationRule.NOT_EMPTY);

    JBPanel<?> appPackageActivity = PanelCreator.createHorizontalRow(appPackage, appActivity);
    appPackageActivity.setAlignmentX(Component.LEFT_ALIGNMENT);
    return appPackageActivity;
  }

  private static void addCurrentAppConfigPanel(final String currentConfig, final Node appiumCapabilitiesNode,
                                               final TextFieldValidator VALIDATOR, final JBPanel<?> appConfigsPanel) {
    JComponent currentAppConfig;
    if (currentConfig.equals(UiSettingsConstants.APPIUM_APP_NAME_KEY)) {
      currentAppConfig = createAppField(appiumCapabilitiesNode, VALIDATOR);
    } else {
      currentAppConfig = createAppConfigsField(appiumCapabilitiesNode, VALIDATOR);
    }
    currentAppConfig.setAlignmentX(Component.LEFT_ALIGNMENT);
    currentAppConfig.setOpaque(false);
    appConfigsPanel.add(currentAppConfig);
  }
}
