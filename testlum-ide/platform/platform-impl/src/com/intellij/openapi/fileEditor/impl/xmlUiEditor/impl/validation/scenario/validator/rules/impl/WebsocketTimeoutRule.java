// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Map;
import java.util.Set;

public class WebsocketTimeoutRule implements XmlValidationRule {

  @Override
  public void validate(Document doc,
                       Document normamizedDocument,
                       Map<Document, Set<Node>> invalidNodesMap,
                       Map<Node, String> errorMessageMap) {
    NodeList websocketNodes = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.websocket"));
    for (int i = 0; i < websocketNodes.getLength(); i++) {
      Node websocketNode = websocketNodes.item(i);
      validateWebsocketNode(websocketNode, doc, invalidNodesMap, errorMessageMap);
    }
  }

  private void validateWebsocketNode(Node websocketNode,
                                     Document doc,
                                     Map<Document, Set<Node>> invalidNodesMap,
                                     Map<Node, String> errorMessageMap) {
    NodeList wsChildren = websocketNode.getChildNodes();
    for (int j = 0; j < wsChildren.getLength(); j++) {
      Node child = wsChildren.item(j);
      if (isElement(child, TestlumNodeNamesBundle.message("node.receive"))) {
        validateReceive(child, doc, invalidNodesMap, errorMessageMap);
      } else if (isElement(child, TestlumNodeNamesBundle.message("node.stomp"))) {
        validateStompNode(child, doc, invalidNodesMap, errorMessageMap);
      }
    }
  }

  private void validateStompNode(Node stompNode,
                                 Document doc,
                                 Map<Document, Set<Node>> invalidNodesMap,
                                 Map<Node, String> errorMessageMap) {
    NodeList stompChildren = stompNode.getChildNodes();
    for (int k = 0; k < stompChildren.getLength(); k++) {
      Node subChild = stompChildren.item(k);
      if (isElement(subChild, TestlumNodeNamesBundle.message("node.receive"))) {
        validateReceive(subChild, doc, invalidNodesMap, errorMessageMap);
      }
    }
  }

  private boolean isElement(Node node, String name) {
    return node.getNodeType() == Node.ELEMENT_NODE && name.equals(node.getNodeName());
  }

  private void validateReceive(Node receiveNode,
                               Document doc,
                               Map<Document, Set<Node>> invalidNodesMap,
                               Map<Node, String> errorMessageMap) {
    NamedNodeMap attributes = receiveNode.getAttributes();
    Node timeoutMillisAttr = attributes.getNamedItem(TestlumAttributeNamesBundle.message("attribute.timeoutMillis"));

    if (timeoutMillisAttr != null) {
      long timeoutMillis = Long.parseLong(timeoutMillisAttr.getNodeValue());
      if (timeoutMillis < 0) {
        addValidationError(doc, receiveNode, invalidNodesMap, errorMessageMap, "Timeout millis should not be negative");
      }
    }
  }
}
