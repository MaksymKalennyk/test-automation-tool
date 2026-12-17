// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.util.xml.config;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.util.text.StringUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import java.util.Collections;
import java.util.List;

public class ConfigXmlUtil {

  public static List<Element> getNodesWithAttribute(String xmlNodeName, String attributeName, Document document) {
    return findNodesByName(document, xmlNodeName).stream()
      .filter(Element.class::isInstance)
      .map(Element.class::cast)
      .filter(node -> node.hasAttribute(attributeName))
      .toList();
  }

  public static List<Node> findNodesByName(Document document, String nodeName) {
    if (document != null && document.getDocumentElement() != null) {
      return XMLUtil.findNodesByName(nodeName, document.getDocumentElement(), true);
    }
    return Collections.emptyList();
  }

  public static void swapNodes(Node parentNode, Node firstNode, Node secondNode) {
    int secondNodeIndex = findNodeIndex(parentNode, secondNode);
    parentNode.replaceChild(secondNode, firstNode);
    XMLUtil.insertToParent(firstNode, (Element)parentNode, secondNodeIndex + 1);
    appendNewLine(parentNode, firstNode);
  }

  private static int findNodeIndex(Node parentNode, Node secondNode) {
    int targetIndex = -1;
    NodeList childNodes = parentNode.getChildNodes();
    for (int i = 0; i < childNodes.getLength(); i++) {
      Node child = childNodes.item(i);
      if (child.getNodeType() != Node.ELEMENT_NODE) {
        continue;
      }
      if (child.equals(secondNode)) {
        removeWhitespaceNode(parentNode, i);
        parentNode.removeChild(child);
        return targetIndex;
      }
      targetIndex++;
    }
    return targetIndex;
  }

  private static void removeWhitespaceNode(Node parentNode, int foundNodeIndex) {
    NodeList childNodes = parentNode.getChildNodes();
    if (foundNodeIndex > 0 && childNodes.getLength() >= foundNodeIndex) {
      Node item = childNodes.item(foundNodeIndex - 1);
      if (item.getNodeType() == Node.TEXT_NODE && StringUtil.isEmptyOrSpaces(item.getTextContent())) {
        parentNode.removeChild(item);
      }
    }
  }

  private static void appendNewLine(Node parentNode, Node firstNode) {
    Document doc = parentNode.getOwnerDocument();
    Text newlineNode = doc.createTextNode("\n");
    XMLUtil.insertAfter(parentNode, firstNode, newlineNode);
  }

}
