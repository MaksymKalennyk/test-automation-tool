// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class PositiveQuantityForSwipeNativeRule implements XmlValidationRule {

  @Override
  public void validate(Document doc, Document normalizedDocument, Map<Document, Set<Node>> invalidNodesMap, Map<Node, String> errorMessageMap) {
    if (doc == null) return;
    validateSwipeNativeNode(doc, TestlumNodeNamesBundle.message("node.swipe"), invalidNodesMap, errorMessageMap);
    validateSwipeNativeNode(doc, TestlumNodeNamesBundle.message("node.swipeNative"), invalidNodesMap, errorMessageMap);
  }

  private static void validateSwipeNativeNode(Document doc, String tagName, Map<Document, Set<Node>> invalidNodesMap,
                                              Map<Node, String> errorMessageMap) {
    NodeList swipeNativeNodes = doc.getElementsByTagName(tagName);
    for (int i = 0; i < swipeNativeNodes.getLength(); i++) {
      Element swipeNativeElement = (Element) swipeNativeNodes.item(i);
      if (swipeNativeElement != null) {
        Optional<Node> elementNodeOpt = XMLUtil.getElementNodes(swipeNativeElement).stream()
          .filter(node -> node.getNodeName().equals(TestlumNodeNamesBundle.message("node.element")) || node.getNodeName().equals(TestlumNodeNamesBundle.message("node.page")))
          .findFirst();
        if (elementNodeOpt.isPresent()) {
          Node elementNode = elementNodeOpt.get();
          boolean isQuantityAttributePresent = XMLUtil.hasNodeAttribute(elementNode, TestlumAttributeNamesBundle.message("attribute.quantity"));
          if (isQuantityAttributePresent){
            String quantityValue = XMLUtil.getNodeAttribute(elementNode, TestlumAttributeNamesBundle.message("attribute.quantity")).getNodeValue();
            try {
              int quantityInteger = Integer.parseInt(quantityValue);
              if (quantityInteger <= 0) {
                errorMessageMap.put(elementNode, "Quantity should be positive number");
                invalidNodesMap.get(doc).add(elementNode);
              }
            } catch (NumberFormatException e) {
              errorMessageMap.put(elementNode, "Quantity should be as an integer");
              invalidNodesMap.get(doc).add(elementNode);
            }
          }
        }
      }
    }
  }
}
