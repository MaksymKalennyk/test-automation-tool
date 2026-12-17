// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator.LocatorIdsHolder;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumIdeBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.*;
import java.util.List;

public class NonExistingLocatorRule implements XmlValidationRule {

  public static final Map<String, String> strategyMap = Map.of(
    TestlumAttributeNamesBundle.message("locatorStrategy.attribute"), TestlumAttributeNamesBundle.message("locator.attribute"),
    TestlumAttributeNamesBundle.message("toLocatorStrategy.attribute"), TestlumAttributeNamesBundle.message("toLocator.attribute"),
    TestlumAttributeNamesBundle.message("fromLocatorStrategy.attribute"), TestlumAttributeNamesBundle.message("fromLocator.attribute")
  );

  private final Map<String, List<Node>> nodesByStrategy = new HashMap<>();

  @Override
  public void validate(Document doc, Document normalizedDocument, Map<Document, Set<Node>> invalidNodesMap, Map<Node, String> errorMessageMap) {
    if (doc == null) return;
    findNodesWithLocatorAttributes(doc);
    for (Map.Entry<String, String> strategyEntry : strategyMap.entrySet()) {
      String locatorName = strategyEntry.getValue();
      List<Node> nodes = nodesByStrategy.get(locatorName);
      if (nodes != null) {
        for (Node node : nodes) {
          processLocatorFieldForStrategy(node, doc, strategyEntry, invalidNodesMap, errorMessageMap);
        }
      }
    }
  }

  protected void processLocatorFieldForStrategy(Node node, Document doc, Map.Entry<String, String> locatorInfo,
                                                Map<Document, Set<Node>> invalidNodesMap, Map<Node, String> errorMessageMap) {
    Node locatorStrategyAttribute = XMLUtil.getNodeAttribute(node, locatorInfo.getKey());
    if (locatorStrategyAttribute != null) {
      boolean isDefaultStrategy = locatorStrategyAttribute.getTextContent().equals("locatorId");
      if (isDefaultStrategy) {
        Node locatorAttribute = XMLUtil.getNodeAttribute(node, locatorInfo.getValue());
        if (locatorAttribute != null) {
          String locatorValue = locatorAttribute.getTextContent();
          if (!locatorValue.contains("{{") && !LocatorIdsHolder.getInstance().getLocatorSuggestions().contains(locatorValue)) {
            addValidationError(doc, node, invalidNodesMap, errorMessageMap, TestlumIdeBundle.message("node.error.locator"));
          }
        }
      }
    }
  }

  protected void findNodesWithLocatorAttributes(Document doc) {
    NodeList nodeList = doc.getElementsByTagName("*");
    for (int i = 0; i < nodeList.getLength(); i++) {
      Node node = nodeList.item(i);
      if (node.getNodeType() == Node.ELEMENT_NODE) {
        Element element = (Element) node;
        for (Map.Entry<String, String> strategyEntry : strategyMap.entrySet()) {
          String locatorName = strategyEntry.getValue();
          if (element.hasAttribute(locatorName)) {
            nodesByStrategy.computeIfAbsent(locatorName, k -> new ArrayList<>()).add(node);
          }
        }
      }
    }
  }
}