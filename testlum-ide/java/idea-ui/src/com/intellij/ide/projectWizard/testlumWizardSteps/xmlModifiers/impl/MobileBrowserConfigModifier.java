// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.CommonUiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.DeviceFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.MobileConnectionType;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.MobileFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

public class MobileBrowserConfigModifier extends AbstractConfigModifier {

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    CommonUiFormData commonMobileBrowserData = configCollector.getMobileBrowserCommonUiFormData();
    Node mobilebrowserNode = createUniqueNode(document, TestlumNodeNamesBundle.message("node.mobilebrowser"));
    setGlobalConfigData(mobilebrowserNode, commonMobileBrowserData, document);
    configCollector.getMobileBrowserDeviceConfigs().forEach(mobileBrowserConfig -> {
      Node newDeviceNode = addCommonDeviceTags(document, mobileBrowserConfig, mobilebrowserNode);
      addSpecificConfigTags(document, newDeviceNode, mobileBrowserConfig, configCollector);
    });
  }

  protected void setGlobalConfigData(Node node, CommonUiFormData data, Document document) {
    MobileFormData mobileBrowserData = (MobileFormData)data;
    createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(data.isEnabled()), node);
    Node screenshotsNode = createEmptyNode(TestlumNodeNamesBundle.message("node.takeScreenshots"), node, document);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(data.isTakeScreenshots()), screenshotsNode);
    Node autowaitNode = createEmptyNode(TestlumNodeNamesBundle.message("node.elementAutowait"), node, document);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.seconds"), String.valueOf(data.getElementAutowait()), autowaitNode);
    createNode(TestlumNodeNamesBundle.message("node.baseUrl"), data.getBaseUrl(), node, document);
    Node connectionNode = createEmptyNode(TestlumNodeNamesBundle.message("node.connection"), node, document);
    Node connectionTypeNode = createEmptyNode(mobileBrowserData.getConnectionType().getConnectionTagName(), connectionNode, document);
    if (mobileBrowserData.getConnectionType() == MobileConnectionType.APPIUM) {
      createNode(TestlumNodeNamesBundle.message("node.serverUrl"), mobileBrowserData.getAppiumUrl(), connectionTypeNode, document);
    }
    createEmptyNode(TestlumNodeNamesBundle.message("node.devices"), node, document);
  }

  protected Node addCommonDeviceTags(Document document, DeviceFormData config, Node mobilrowsereNode) {
    Node devicesNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.devices"), mobilrowsereNode, true);
    Node deviceNode = createEmptyNode(TestlumNodeNamesBundle.message("node.device"), devicesNode, document);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isDeviceEnabled()), deviceNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.alias"), config.getAlias(), deviceNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.platformName"), config.getPlatformName(), deviceNode);
    return deviceNode;
  }

  private void addSpecificConfigTags(Document document, Node deviceNode, DeviceFormData config, ConfigCollector configCollector) {
    MobileConnectionType connectionType = configCollector.getMobileBrowserCommonUiFormData().getConnectionType();
    boolean isAppiumConnection = connectionType == MobileConnectionType.APPIUM;
    Node capabilitiesNode = createEmptyNode(connectionType.getCapabilitiesTagName(), deviceNode, document);
    createNode(TestlumNodeNamesBundle.message("node.deviceName"), isAppiumConnection ? config.getAppiumDeviceName() : config.getBrowserStackDeviceName(), capabilitiesNode, document);
    createNode(TestlumNodeNamesBundle.message("node.platformVersion"), isAppiumConnection ? config.getAppiumPlatformVersion() : config.getBrowserStackPlatformVersion(), capabilitiesNode, document);
    if (isAppiumConnection) {
      createNode(TestlumNodeNamesBundle.message("node.udid"), config.getAppiumUdid(), capabilitiesNode, document);
    }
  }
}
