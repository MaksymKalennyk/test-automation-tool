// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.CommonUiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.MobileConnectionType;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.nativeDevice.NativeDeviceFormData;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.TriConsumer;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.Map;

import static com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl.NativeConfigModifier.MobileConnectionTypeWithOptions.*;

public class NativeConfigModifier extends MobileBrowserConfigModifier {

  private final Map<MobileConnectionTypeWithOptions, TriConsumer<NativeDeviceFormData, Node, Document>> consumerMap = Map.of(
    APPIUM_WITH_PACKAGE, (data, node, doc) -> {
      createNode(TestlumNodeNamesBundle.message("node.udid"), data.getAppiumUdid(), node, doc);
      addAppPackageNodes(doc, data, node);
    },
    APPIUM_WITHOUT_PACKAGE, (data, node, doc) -> {
      createNode(TestlumNodeNamesBundle.message("node.udid"), data.getAppiumUdid(), node, doc);
      addAppNode(doc, data, node);
    },
    BROWSER_STACK_WITH_GOOGLE, (data, node, doc) -> {
      addAppNode(doc, data, node);
      addGooglePlayCredentialsNodes(doc, data, node);
    },
    BROWSER_STACK_WITHOUT_GOOGLE, (data, node, doc) -> {
      addAppNode(doc, data, node);
    }
  );

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    CommonUiFormData commonNativeBrowserData = configCollector.getNativeCommonUiFormData();
    Node nativeNode = createUniqueNode(document, TestlumNodeNamesBundle.message("node.native"));
    setGlobalConfigData(nativeNode, commonNativeBrowserData, document);
    Node baseUrlNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.baseUrl"), nativeNode, false);
    if (baseUrlNode != null) {
      nativeNode.removeChild(baseUrlNode);
    }
    configCollector.getNativeDeviceConfigs().forEach(nativeDeviceConfig -> {
      Node newDeviceNode = addCommonDeviceTags(document, nativeDeviceConfig, nativeNode);
      addSpecificConfigTags(document, newDeviceNode, nativeDeviceConfig, configCollector);
    });
  }

  private void addSpecificConfigTags(Document document, Node deviceNode, NativeDeviceFormData config, ConfigCollector configCollector) {
    MobileConnectionType connectionType = configCollector.getNativeCommonUiFormData().getConnectionType();
    boolean isAppiumConnection = connectionType == MobileConnectionType.APPIUM;
    MobileConnectionTypeWithOptions caseKey = isAppiumConnection
              ? (config.isAppPackageSelected() ? APPIUM_WITH_PACKAGE : APPIUM_WITHOUT_PACKAGE)
              : (config.isGooglePlaySelected() ? BROWSER_STACK_WITH_GOOGLE : BROWSER_STACK_WITHOUT_GOOGLE);
    Node capabilitiesNode = addCommonDeviceNodes(document, deviceNode, config, connectionType, isAppiumConnection);
    consumerMap.get(caseKey).accept(config, capabilitiesNode, document);
    deviceNode.appendChild(capabilitiesNode);
  }

  private Node addCommonDeviceNodes(Document document,
                       Node deviceNode,
                       NativeDeviceFormData config,
                       MobileConnectionType connectionType,
                       boolean isAppiumConnection) {
    Node capabilitiesNode = createEmptyNode(connectionType.getCapabilitiesTagName(), deviceNode, document);
    createNode(TestlumNodeNamesBundle.message("node.deviceName"),
               isAppiumConnection ? config.getAppiumDeviceName() : config.getBrowserStackDeviceName(), capabilitiesNode, document);
    createNode(TestlumNodeNamesBundle.message("node.platformVersion"),
               isAppiumConnection ? config.getAppiumPlatformVersion() : config.getBrowserStackPlatformVersion(), capabilitiesNode, document);
    return capabilitiesNode;
  }

  private void addAppPackageNodes(Document document, NativeDeviceFormData config, Node capabilitiesNode) {
    createNode(TestlumNodeNamesBundle.message("node.appPackage"), config.getAppPackage(), capabilitiesNode, document);
    createNode(TestlumNodeNamesBundle.message("node.appActivity"), config.getAppActivity(), capabilitiesNode, document);
  }

  private void addAppNode(Document document, NativeDeviceFormData config, Node capabilitiesNode) {
    createNode(TestlumNodeNamesBundle.message("node.app"), config.getApp(), capabilitiesNode, document);
  }

  private void addGooglePlayCredentialsNodes(Document document, NativeDeviceFormData config, Node capabilitiesNode) {
    Node googlePlayLoginNode = createEmptyNode(TestlumNodeNamesBundle.message("node.google.play.login"), capabilitiesNode, document);
    createNode(TestlumNodeNamesBundle.message("node.google.play.email"), config.getGooglePlayEmail(), googlePlayLoginNode, document);
    createNode(TestlumNodeNamesBundle.message("node.google.play.password"), config.getGooglePlayPassword(), googlePlayLoginNode, document);
  }

  enum MobileConnectionTypeWithOptions {
    APPIUM_WITH_PACKAGE, APPIUM_WITHOUT_PACKAGE, BROWSER_STACK_WITH_GOOGLE, BROWSER_STACK_WITHOUT_GOOGLE
  }
}
