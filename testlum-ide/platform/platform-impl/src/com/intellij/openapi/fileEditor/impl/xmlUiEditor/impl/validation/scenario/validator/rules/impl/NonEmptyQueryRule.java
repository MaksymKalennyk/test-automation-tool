// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Map;
import java.util.Set;

public class NonEmptyQueryRule implements XmlValidationRule {

  @Override
  public void validate(Document doc, Document normalizedDocument, Map<Document, Set<Node>> invalidNodesMap, Map<Node, String> errorMessageMap) {
    if (doc == null) return;
    NodeList queryNodes = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.query"));
    for (int i = 0; i < queryNodes.getLength(); i++) {
      Element queryElement = (Element) queryNodes.item(i);
      if (queryElement != null) {
        String content = queryElement.getTextContent().trim();
        if (content.isEmpty()) {
          invalidNodesMap.get(doc).add(queryElement);
          addValidationError(doc, queryElement, invalidNodesMap, errorMessageMap,
                             "Query cannot be empty");
        }
      }
    }
  }
}
