// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.util.text.Strings;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public abstract class AbstractConfigModifier {

  public abstract void apply(Document document, ConfigCollector configCollector);

  protected Node createUniqueNode(Document document, String nodeName) {
    NodeList tagList = document.getElementsByTagName(nodeName);
    if (tagList.getLength() > 0) {
      Node mainNode = tagList.item(0);
      document.getDocumentElement().removeChild(mainNode);
    }
    return getExistingParentNode(document, nodeName);
  }

  protected Node getExistingParentNode(Document document, String tagName) {
    NodeList tagList = document.getElementsByTagName(tagName);
    if (tagList.getLength() < 1) {
      Element newNode = document.createElement(tagName);
      XMLUtil.insertNodeBeforeComment(document, newNode);
      return newNode;
    }
    return tagList.item(0);
  }

  protected Node createNode(String nodeName, String text, Node parentNode, Document document) {
    if (Strings.isNotEmpty(text)) {
      Element newNode = document.createElement(nodeName);
      newNode.setTextContent(text);
      parentNode.appendChild(newNode);
      return newNode;
    }
    return null;
  }

  protected Node createEmptyNode(String nodeName, Node parentNode, Document document) {
    Element newNode = document.createElement(nodeName);
    parentNode.appendChild(newNode);
    return newNode;
  }

  protected void createAttribute(String attributeName, String text, Node node) {
    if (Strings.isNotEmpty(text) && node instanceof Element element) {
      element.setAttribute(attributeName, text);
    }
  }
}
