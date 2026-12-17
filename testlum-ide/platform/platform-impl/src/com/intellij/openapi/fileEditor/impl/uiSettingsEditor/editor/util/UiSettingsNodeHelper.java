// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.OrderedXmlInserter;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.*;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.NodeOrderingUtil.*;

public class UiSettingsNodeHelper {

  private static final OrderedXmlInserter GENERAL_CONFIGURATION_ORDERED_INSERTER = new OrderedXmlInserter(WEB_GENERAL_ORDER_STRATEGY);

  public static Node findNodeOrCreate(String name, Node parentNode) {
    return findNodeOrCreate(name, parentNode, "");
  }

  public static Node findNodeOrCreate(String name, Node parentNode, OrderedXmlInserter orderedInserter) {
    return findNodeOrCreate(name, parentNode, "", orderedInserter);
  }

  public static Node findNodeOrCreate(String name, Node parentNode, String defaultValue) {
    Node node = XMLUtil.findNodeByName(name, parentNode, false);
    if (node == null) {
      node = createNode(parentNode.getOwnerDocument(), name, defaultValue);
      parentNode.appendChild(node);
    }
    return node;
  }

  public static Node findNodeOrCreate(String name, Node parentNode, String defaultValue, OrderedXmlInserter orderedInserter) {
    Node node = XMLUtil.findNodeByName(name, parentNode, false);
    if (node == null) {
      node = createNode(parentNode.getOwnerDocument(), name, defaultValue);
      orderedInserter.insert(parentNode, (Element)node);
    }
    return node;
  }

  public static Node findAttribute(String name, Node parentNode) {
    Node attribute = null;
    if (parentNode != null) {
      attribute = XMLUtil.getNodeAttribute(parentNode, name);
    }
    return attribute;
  }

  public static Node findBooleanAttributeOrCreate(String name, Node parentNode) {
    return findAttributeOrCreate(name, parentNode, "false");
  }

  public static Node findAttributeOrCreate(String name, Node parentNode, String defaultValue) {
    NamedNodeMap attributes = parentNode.getAttributes();
    Node attribute = null;
    if (attributes != null && attributes.getLength() > 0) {
      attribute = attributes.getNamedItem(name);
    }

    if (attribute == null) {
      attribute = createAndSetAttribute(parentNode, name, defaultValue);
    }
    return attribute;
  }

  public static Node createNode(Document dom, String name, String defaultVale) {
    Node newNode = dom.createElement(name);
    newNode.setTextContent(defaultVale);
    return newNode;
  }

  public static Node createAndAppendNode(Node parentNode, String name) {
    Node newNode = parentNode.getOwnerDocument().createElement(name);
    parentNode.appendChild(newNode);
    return newNode;
  }

  public static Attr createAttribute(Document dom, String name) {
    return dom.createAttribute(name);
  }

  public static Node createAndSetAttribute(Node parentNode, String name, String value) {
    Document dom = parentNode.getOwnerDocument();
    Element el = (Element) parentNode;
    Attr attribute = dom.createAttribute(name);
    attribute.setValue(value);
    el.setAttributeNode(attribute);
    return attribute;
  }

  public static void setAttributeOrRemove(Node parentNode, String name, String value) {
    if (parentNode instanceof Element element) {
      if (value != null && !value.trim().isEmpty()) {
        element.setAttribute(name, value);
      } else {
        element.removeAttribute(name);
      }
    }
  }

  public static Node findExistingCapability(Node deviceNode) {
    NodeList deviceChildNodeList = deviceNode.getChildNodes();

    for (int i = 0; i < deviceChildNodeList.getLength(); i++) {
      Node deviceChildNode = deviceChildNodeList.item(i);
      if (deviceChildNode.getNodeName().equals(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.appium"))
          || deviceChildNode.getNodeName().equals(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.browserstack"))) {
        return deviceChildNode;
      }
    }
    return null;
  }

  public static Node createCapabilitiesNode(Node deviceNode) {
    Document dom = deviceNode.getOwnerDocument();
    Element capabilitiesNode = dom.createElement(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities"));
    new OrderedXmlInserter(WEB_GENERAL_ORDER_STRATEGY).insert(deviceNode, capabilitiesNode);
    return capabilitiesNode;
  }

  public static String determineDeviceSection(Node deviceNode) {
    Node devicesNode = deviceNode.getParentNode();
    Node section = devicesNode.getParentNode();
    return section.getNodeName();
  }

  public static void generateWebNodes(Node webNode) {
    initBaseWebAttributes(webNode);
    if (isWebNode(webNode)) {
      generateAutoHealingNodes(webNode);
    }
    generateBrowserSettingsStructure(webNode);
  }

  private static boolean isWebNode(Node node) {
    return node.getNodeName().equals(TestlumConfigurationTagNamesBundle.message("ui-settings.web"));
  }

  private static void initBaseWebAttributes(Node webNode) {
    findBooleanAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("config.enabled"), webNode);
    findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.base-url"), webNode,
                     UiSettingsConstants.BASE_URL_DEFAULT, GENERAL_CONFIGURATION_ORDERED_INSERTER);
  }

  private static void generateAutoHealingNodes(Node webNode) {
    Node autoHealingNode = findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.autoHealing"), webNode, "",
                                            GENERAL_CONFIGURATION_ORDERED_INSERTER);
    findBooleanAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("config.enabled"), autoHealingNode);
    findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.mode"), autoHealingNode, TestlumConfigurationTagNamesBundle.message("ui-settings.soft"));
  }

  private static void generateBrowserSettingsStructure(Node webNode) {
    Node browserSettingsNode = findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.settings"),
                                                webNode, GENERAL_CONFIGURATION_ORDERED_INSERTER);
    Node takeScreenshotNode = findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.take-screenshots"),
                                               browserSettingsNode, GENERAL_CONFIGURATION_ORDERED_INSERTER);
    findBooleanAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("config.enabled"), takeScreenshotNode);
    Node elementAutowaitNode = findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.element-autowait"),
                                                browserSettingsNode, GENERAL_CONFIGURATION_ORDERED_INSERTER);
    findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.element-autowait.seconds"),
                          elementAutowaitNode, UiSettingsConstants.ELEMENT_AUTOWAIT_SECONDS_DEFAULT);
    findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browsers"), browserSettingsNode, GENERAL_CONFIGURATION_ORDERED_INSERTER);
  }

  public static void ensureWebStructureExists(Node webNode, Node rootNode) {
    if (webNode.getParentNode() == null && rootNode != null) {
      rootNode.appendChild(webNode);
    }

    Node settings = findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.settings"),
                                     webNode, GENERAL_CONFIGURATION_ORDERED_INSERTER);
    findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browsers"), settings, GENERAL_CONFIGURATION_ORDERED_INSERTER);
  }

  public static void cleanupWebStructureIfEmpty(Node webNode) {
    Node settings = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.settings"), webNode, false);
    if (settings == null) {
      return;
    }

    Node browsers = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.browsers"), settings, false);
    if (browsers == null) {
      return;
    }
    if (XMLUtil.getChildElements(browsers).isEmpty()) {
      Node enabledNode = findAttribute(TestlumConfigurationTagNamesBundle.message("config.enabled"), webNode);
      if (enabledNode == null || !Boolean.parseBoolean(enabledNode.getTextContent())) {
        Node root = webNode.getParentNode();
        if (root != null) {
          root.removeChild(webNode);
        }
      }
    }
  }

  public static String resolvePrefix(Node configNode) {
    return configNode != null && "mobilebrowser".equals(configNode.getNodeName())
           ? UiSettingsConstants.EMPTY_MOBILE_DEVICE_ALIAS_PREFIX
           : UiSettingsConstants.EMPTY_NATIVE_DEVICE_ALIAS_PREFIX;
  }
}
