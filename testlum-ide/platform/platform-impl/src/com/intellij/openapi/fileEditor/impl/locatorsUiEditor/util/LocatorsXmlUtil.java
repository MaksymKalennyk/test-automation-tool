// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util;

import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.entity.LocatorType;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.shared.util.xml.config.ConfigXmlUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.Component;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.*;

public class LocatorsXmlUtil {

  public static void initDefaultLocatorFileStructure(Document document, Path file, String rootTagName) {
    if (document != null) {
      Element rootElement = document.createElement(rootTagName);
      rootElement.setAttribute("xmlns", "http://www.knubisoft.com/testlum/testing/model/pages");
      rootElement.setAttribute("xmlns:xsi", "http://www.w3.org/2001/XMLSchema-instance");
      rootElement.setAttribute("xsi:schemaLocation",
              "http://www.knubisoft.com/testlum/testing/model/pages " + rootTagName + ".xsd");
      DOMUtil.writeDomIntoFile(document, file, false);
    }
  }

  public static String getLocatorIdFromNodeOrLinkTracker(Element locatorNode, VirtualFile file) {
    String locatorIdAttribute = locatorNode.getAttribute(LOCATOR_ID_ATTRIBUTE);
    if (StringUtil.isEmptyOrSpaces(locatorIdAttribute)) {
      return LinkTracker.getInstance(ActiveProjectHolder.getActiveProject())
        .findLinkFor(file, locatorNode);
    }
    return LocatorsFileUtil.getFullyQualifiedLocatorId(locatorIdAttribute, file);
  }

  public static Node createIncludeNode(Document domDocument) {
    String xmlNamespace = domDocument.getDocumentElement().getNamespaceURI();
    Node rootElement = domDocument.getDocumentElement();
    Element newIncludeNode = domDocument.createElementNS(xmlNamespace, LOCATORS_INCLUDE_NODE_NAME);
    newIncludeNode.setAttributeNode(domDocument.createAttribute(LOCATORS_INCLUDE_COMPONENT_ATTRIBUTE));
    Node detailsNode = XMLUtil.findNodeByName(LOCATOR_DETAILS_NODE, rootElement, false);
    if (detailsNode != null) {
      XMLUtil.insertAfter(rootElement, detailsNode, newIncludeNode);
    }
    return newIncludeNode;
  }

  public static void removeIncludeNode(Node includeNode, JBPanel<?> parentPanel, Box fieldRow) {
    Node parentNode = includeNode.getParentNode();
    if (parentNode != null) {
      Node nextSibling = includeNode.getNextSibling();
      parentNode.removeChild(includeNode);
      XMLUtil.removeNodeIfNewLine(nextSibling);
      parentPanel.remove(fieldRow);
    }
  }

  public static Element createLocatorNode(Document domDocument) {
    String xmlNamespace = domDocument.getDocumentElement().getNamespaceURI();
    Element locatorNode = domDocument.createElementNS(xmlNamespace, LOCATOR_NODE_NAME);
    locatorNode.setAttribute(LOCATOR_ID_ATTRIBUTE, "");
    Node locatorsNode = XMLUtil.getExistingNode(domDocument.getDocumentElement(), LOCATORS_NODE_NAME);
    locatorsNode.appendChild(locatorNode);
    return locatorNode;
  }

  public static Element createDefaultLocatorTypeNode(Node locatorNode, Document domDocument) {
    String xmlNamespace = domDocument.getDocumentElement().getNamespaceURI();
    Element defaultTypeNode = domDocument.createElementNS(xmlNamespace, LOCATOR_XPATH_TYPE);
    locatorNode.appendChild(defaultTypeNode);
    return defaultTypeNode;
  }

  public static Element replaceLocatorTypeNodes(LocatorType selectedType, Node locatorTypeNodeToReplace) {
    Document domDocument = locatorTypeNodeToReplace.getOwnerDocument();
    String xmlNamespace = domDocument.getDocumentElement().getNamespaceURI();
    Element newTypeNode = domDocument.createElementNS(xmlNamespace, selectedType.getTagName());
    newTypeNode.setTextContent(locatorTypeNodeToReplace.getTextContent());
    locatorTypeNodeToReplace.getParentNode()
      .replaceChild(newTypeNode, locatorTypeNodeToReplace);
    return newTypeNode;
  }

  public static void removeLocatorTypeNode(Node locatorTypeNode) {
    Node nextNode = locatorTypeNode.getNextSibling();
    Node parentNode = locatorTypeNode.getParentNode();
    if (XMLUtil.isNodeWhitespace(nextNode)) {
      parentNode.removeChild(nextNode);
    }
    parentNode.removeChild(locatorTypeNode);
  }

  public static Consumer<Component> getSwapNodesConsumer(Node locatorNode) {
    return replaceComponent -> {
      if (!(replaceComponent instanceof JComponent replaceJComponent)) {
        return;
      }
      Optional.ofNullable(replaceJComponent.getClientProperty(LOCATORS_PANEL_NODE_KEY)).ifPresent(node -> {
        if (node instanceof Node replaceNode) {
          ConfigXmlUtil.swapNodes(replaceNode.getParentNode(), locatorNode, replaceNode);
        }
      });
    };
  }

  public static boolean locatorIdExistsInDocument(final String text, final Node currentAttribute, final Document document) {
    Node locatorsNode = XMLUtil.getExistingNode(document.getDocumentElement(), "locators");
    if (locatorsNode == null) {
      return false;
    }
    for (Node locatorNode : XMLUtil.getChildElements(locatorsNode)) {
      Node idAttr = XMLUtil.getNodeAttribute(locatorNode, LOCATOR_ID_ATTRIBUTE);
      if (idAttr != null && idAttr != currentAttribute && text.equals(idAttr.getTextContent())) {
        return true;
      }
    }
    return false;
  }
}
