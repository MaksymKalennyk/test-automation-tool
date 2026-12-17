// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.CommonUiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi.BrowserType;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi.WebUIFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi.WebUIType;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.FormDataConsumer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.util.text.Strings;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.List;

public class WebUiConfigModifier extends AbstractConfigModifier {

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    CommonUiFormData commonWebUiData = configCollector.getWebCommonUiFormData();
    Node webNode = createUniqueNode(document, TestlumNodeNamesBundle.message("node.web"));
    setGlobalWebData(webNode, commonWebUiData, document, configCollector);

    configCollector.getWebUIConfigs().forEach(browserConfig -> {
      Node newBrowserNode = addCommonBrowsersTags(document, browserConfig, webNode);

      List<FormDataConsumer<Document, Node, WebUIFormData>> configHandlers = List.of(
        this::addLocalBrowserConfigTags,
        this::addRemoteBrowserConfigTags,
        this::addDockerBrowserConfigTags,
        this::addStackBrowserConfigTags
      );
      configHandlers.forEach(tagHandler -> tagHandler.consume(document, newBrowserNode, browserConfig));
    });
  }

  private void setGlobalWebData(Node node, CommonUiFormData data, Document document, ConfigCollector configCollector) {
    createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(data.isEnabled()), node);
    createNode(TestlumNodeNamesBundle.message("node.baseUrl"), data.getBaseUrl(), node, document);
    Node autoHealingNode = createEmptyNode(TestlumNodeNamesBundle.message("node.autoHealing"), node, document);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), "false", autoHealingNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.autoHealing.mode"), TestlumAttributeNamesBundle.message("attribute.autoHealing"), autoHealingNode);
    Node browserSettingsNode = createEmptyNode(TestlumNodeNamesBundle.message("node.browserSettings"), node, document);
    Node screenshotsNode = createEmptyNode(TestlumNodeNamesBundle.message("node.takeScreenshots"), browserSettingsNode, document);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(data.isTakeScreenshots()), screenshotsNode);
    Node autowaitNode = createEmptyNode(TestlumNodeNamesBundle.message("node.elementAutowait"), browserSettingsNode, document);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.seconds"), String.valueOf(data.getElementAutowait()), autowaitNode);
    if (!configCollector.getWebUIConfigs().isEmpty()) {
      createEmptyNode(TestlumNodeNamesBundle.message("node.browsers"), browserSettingsNode, document);
    }
  }

  private Node addCommonBrowsersTags(Document document, WebUIFormData config, Node webNode) {
    Node browsersNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.browsers"), webNode, true);
    Node browserNode = createEmptyNode(config.getType().getTagName(), browsersNode, document);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isBrowserEnabled()), browserNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.alias"), config.getAlias(), browserNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.maximizedBrowserWindow"), String.valueOf(config.isMaximizedBrowserWindow()), browserNode);
    if (config.getType() != WebUIType.SAFARI) {
      createAttribute(TestlumAttributeNamesBundle.message("attribute.headlessMode"), String.valueOf(config.isHeadlessMode()), browserNode);
    }
    if (Strings.isNotEmpty(config.getBrowserWindowSize())) {
      createAttribute(TestlumAttributeNamesBundle.message("attribute.browserWindowSize"), config.getBrowserWindowSize(), browserNode);
    }
    Node browserTypeNode = createEmptyNode(TestlumNodeNamesBundle.message("node.browserType"), browserNode, document);
    createEmptyNode(config.getBrowserType().getTagName(), browserTypeNode, document);
    return browserNode;
  }

  private void addLocalBrowserConfigTags(Document document, Node browserNode, WebUIFormData config) {
    if (config.getBrowserType() != BrowserType.LOCAL) return;
    Node localBrowserNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.localBrowser"), browserNode, true);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.driverVersion"), config.getDriverVersion(), localBrowserNode);
  }

  private void addRemoteBrowserConfigTags(Document document, Node browserNode, WebUIFormData config) {
    if (config.getBrowserType() != BrowserType.REMOTE) return;
    Node remoteBrowserNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.remoteBrowser"), browserNode, true);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.browserVersion"), config.getBrowserVersion(), remoteBrowserNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.remoteBrowserURL"), config.getRemoteBrowserURL(), remoteBrowserNode);
  }

  private void addDockerBrowserConfigTags(Document document, Node browserNode, WebUIFormData config) {
    if (config.getBrowserType() != BrowserType.DOCKER) return;
    Node dockerBrowserNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.browserInDocker"), browserNode, true);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.browserVersion"), config.getBrowserVersion(), dockerBrowserNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.enableVNC"), String.valueOf(config.isEnableVNC()), dockerBrowserNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.dockerNetwork"), config.getDockerNetwork(), dockerBrowserNode);
    if (config.isScreenRecordingEnabled()){
      Node recordingNode = createEmptyNode(TestlumNodeNamesBundle.message("node.screenRecording"), dockerBrowserNode, document);
      createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isScreenRecordingEnabled()), recordingNode);
      createAttribute(TestlumAttributeNamesBundle.message("attribute.outputFolder"), config.getScreenRecordingOutputFolder(), recordingNode);
    }
  }

  private void addStackBrowserConfigTags(Document document, Node browserNode, WebUIFormData config) {
    if (config.getBrowserType() != BrowserType.BROWSER_STACK) return;
    Node browserStackNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.browserStack"), browserNode, true);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.browserVersion"), config.getBrowserVersion(), browserStackNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.os"), config.getOs(), browserStackNode);
    createAttribute(TestlumAttributeNamesBundle.message("attribute.osVersion"), config.getOsVersion(), browserStackNode);
  }
}
