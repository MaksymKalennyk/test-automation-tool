// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.OrderedXmlInserter;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.SavedXmlNodesHolder;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiConfigurationType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.NodeOrderingUtil.CONFIG_NODES_ORDER_STRATEGY;

public final class UiSettingsXmlUtil {

  private static final List<String> BROWSER_ARGUMENTS = List.of(
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.arguments.edge"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.arguments.chrome"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browser.arguments.firefox")
  );
  private static final List<String> CONFIG_NODE_NAMES = List.of(
    TestlumConfigurationTagNamesBundle.message("ui-settings.web"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.mobilebrowser"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.native"),
    TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login")
  );
  private static final String HEADLESS_MODE = TestlumConfigurationTagNamesBundle.message("ui-settings.browser.headless-mode");
  private static final String KEEP_DOWNLOADED_FILES = TestlumConfigurationTagNamesBundle.message("ui-settings.browser.keep-downloaded-files");
  private static final OrderedXmlInserter GENERAL_CONFIGURATION_ORDERED_INSERTER = new OrderedXmlInserter(NodeOrderingUtil.WEB_GENERAL_ORDER_STRATEGY);

  public static Node renameBrowserNode(Node browserNode, String key) {
    if (browserNode.getNodeName().equals(key)) {
      return browserNode;
    }
    Element newBrowserNode = browserNode.getOwnerDocument().createElement(key);
    List<Node> childrenToMove = collectNodeChildren(browserNode);
    appendChildrenToNode(childrenToMove, newBrowserNode, key);
    moveBrowserNodeAttributes(browserNode, key, newBrowserNode);
    Node parentNode = browserNode.getParentNode();
    if (parentNode != null) {
      parentNode.replaceChild(newBrowserNode, browserNode);
    }
    return newBrowserNode;
  }

  public static boolean isSafariBrowser(Node browserNode) {
    return TestlumConfigurationTagNamesBundle.message("ui-settings.browser.safari").equals(browserNode.getNodeName());
  }

  public static Node createDefaultBrowserTypeNode(Node browserNode) {
    Element browserTypeNode;
    Document document = browserNode.getOwnerDocument();
    browserTypeNode = document.createElement(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.type"));
    GENERAL_CONFIGURATION_ORDERED_INSERTER.insert(browserNode, browserTypeNode);
    return browserTypeNode;
  }

  public static Node createDefaultLocalBrowserNode(Node browserTypeNode) {
    Document document = browserTypeNode.getOwnerDocument();
    Element localBrowserNode = document.createElement(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.local-browser"));
    browserTypeNode.appendChild(localBrowserNode);
    return localBrowserNode;
  }

  public static void removeCapabilitiesNodeFromDevice(Node deviceNode) {
    Optional.ofNullable(XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities"), deviceNode, true))
      .ifPresent(node -> {
        XMLUtil.removeNodeFromParent(node);
      });
  }

  public static String getArgumentsNodeNameByBrowserNode(Node browserNode) {
    return switch (browserNode.getNodeName()) {
      case "chrome" -> "chromeOptionsArguments";
      case "edge" -> "edgeOptionsArguments";
      case "firefox" -> "firefoxOptionsArguments";
      default -> null;
    };
  }

  public static void removeArgumentsNodeFromBrowser(Node browserNode) {
    if (!isSafariBrowser(browserNode)) {
      Optional.ofNullable(XMLUtil.findNodeByName(getArgumentsNodeNameByBrowserNode(browserNode), browserNode, true))
        .ifPresent(node -> {
          XMLUtil.removeNodeFromParent(node);
        });
    }
  }

  public static Node createArgumentsNode(Node browserNode) {
    String argumentsNodeName = getArgumentsNodeNameByBrowserNode(browserNode);
    Document document = browserNode.getOwnerDocument();
    Element argumentsNode = document.createElement(argumentsNodeName);
    GENERAL_CONFIGURATION_ORDERED_INSERTER.insert(browserNode, argumentsNode);
    return argumentsNode;
  }

  private static List<Node> collectNodeChildren(Node browserNode) {
    List<Node> childrenToMove = new ArrayList<>();
    NodeList nodes = browserNode.getChildNodes();
    for (int i = 0; i < nodes.getLength(); i++) {
      childrenToMove.add(nodes.item(i));
    }
    return childrenToMove;
  }

  private static void appendChildrenToNode(List<Node> childrenToMove, Element newBrowserNode, String key) {
    for (Node childNode : childrenToMove) {
      String childNodeName = childNode.getNodeName();
      if (BROWSER_ARGUMENTS.contains(childNodeName)) {
        renameArgumentsNode(key, newBrowserNode, childNode);
        continue;
      }
      newBrowserNode.appendChild(childNode);
    }
  }

  private static void moveBrowserNodeAttributes(Node browserNode, String key, Element newBrowserNode) {
    NamedNodeMap attributes = browserNode.getAttributes();
    if (attributes.getNamedItem(HEADLESS_MODE) == null) {
      Attr headlessModeAttr = newBrowserNode.getOwnerDocument().createAttribute(HEADLESS_MODE);
      headlessModeAttr.setValue("false");
      attributes.setNamedItem(headlessModeAttr);
    }
    if (attributes.getNamedItem(KEEP_DOWNLOADED_FILES) == null) {
      Attr keepDownloadedFilesAttr = newBrowserNode.getOwnerDocument().createAttribute(KEEP_DOWNLOADED_FILES);
      keepDownloadedFilesAttr.setValue("false");
      attributes.setNamedItem(keepDownloadedFilesAttr);
    }
    for (int i = 0; i < attributes.getLength(); i++) {
      Node attribute = attributes.item(i);
      String attributeName = attribute.getNodeName();
      String attributeValue = attribute.getNodeValue();
      if (key.equals("safari") && HEADLESS_MODE.equals(attributeName)) {
        continue;
      }
      newBrowserNode.setAttribute(attributeName, attributeValue);
    }
  }

  public static Node getConfigNode(String nodeName, Node parentNode, SavedXmlNodesHolder xmlNodesHolder) {
    Node node = XMLUtil.findNodeByName(nodeName, parentNode, false);
    if (node == null) {
      return getSavedConfigNodeOrCreateNew(nodeName, parentNode, xmlNodesHolder);
    }
    return node;
  }

  private static Node getSavedConfigNodeOrCreateNew(String nodeName, Node parentNode, SavedXmlNodesHolder xmlNodesHolder) {
    UiConfigurationType type = UiSettingsUIUtil.getTypeByNodeName(nodeName);
    return xmlNodesHolder.getSavedNodeByType(type)
      .orElseGet(() -> {
        Node newNode = UiSettingsNodeHelper.createNode(parentNode.getOwnerDocument(), nodeName, "");
        new OrderedXmlInserter(CONFIG_NODES_ORDER_STRATEGY).insert(parentNode, (Element)newNode);
        return newNode;
      });
  }

  public static Node importConfigNode(Document document, Node savedNode) {
    Node importedNode = document.importNode(savedNode, true);
    String nodeName = importedNode.getNodeName();
    int configNodeOrder  = CONFIG_NODE_NAMES.indexOf(nodeName);
    if (configNodeOrder == -1) {
      document.getDocumentElement().appendChild(importedNode);
      return importedNode;
    }
    Node siblingNode = findConfigSiblingNode(document, CONFIG_NODE_NAMES, configNodeOrder);
    if (siblingNode != null) {
      document.getDocumentElement().insertBefore(importedNode, siblingNode);
    } else {
      document.getDocumentElement().appendChild(importedNode);
    }
    return importedNode;
  }

  private static Node findConfigSiblingNode(Document document, List<String> xsdOrder, int configNodeOrder) {
    Node siblingNode = null;
    NodeList childNodes = document.getDocumentElement().getChildNodes();
    for (int i = 0; i < childNodes.getLength(); i++) {
      Node child = childNodes.item(i);
      if (child.getNodeType() == Node.ELEMENT_NODE) {
        int childOrder = xsdOrder.indexOf(child.getNodeName());
        if (childOrder > configNodeOrder) {
          siblingNode = child;
          break;
        }
      }
    }
    return siblingNode;
  }

  public static boolean isConfigNodeValid(final Node nodeToValidate) {
    if (nodeToValidate == null) {
      return false;
    }
    boolean configEnabled = Boolean.parseBoolean(((Element)nodeToValidate).getAttribute("enabled"));
    if (configEnabled) {
      return true;
    }

    Node browsersNode = XMLUtil.findNodeByName("browsers", nodeToValidate, true);
    Node devicesNode = XMLUtil.findNodeByName("devices", nodeToValidate, true);
    boolean hasBrowsers = browsersNode != null && !XMLUtil.getChildElements(browsersNode).isEmpty();
    boolean hasDevices = devicesNode != null && !XMLUtil.getChildElements(devicesNode).isEmpty();
    if (hasBrowsers || hasDevices) {
      return true;
    } else {
      return false;
    }
  }

  private static void renameArgumentsNode(String key, Node newBrowserNode, Node childNode) {
    if (!key.equals("safari")) {
      Element newArgumentsNode = newBrowserNode.getOwnerDocument().createElement(key + "OptionsArguments");
      for (Node argumentNode : collectNodeChildren(childNode)) {
        newArgumentsNode.appendChild(argumentNode);
      }
      newBrowserNode.appendChild(newArgumentsNode);
    }
  }
}
