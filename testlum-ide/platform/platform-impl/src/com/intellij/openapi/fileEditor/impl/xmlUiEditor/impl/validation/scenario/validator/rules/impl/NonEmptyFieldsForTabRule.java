// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.util.text.Strings;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Map;
import java.util.Set;

public class NonEmptyFieldsForTabRule implements XmlValidationRule {

  @Override
  public void validate(Document doc, Document normalizedDocument, Map<Document, Set<Node>> invalidNodesMap, Map<Node, String> errorMessageMap) {
    if (doc == null) return;
    NodeList tabNodes = doc.getElementsByTagName("tab");
    for (int i = 0; i < tabNodes.getLength(); i++) {
      Element tabElement = (Element) tabNodes.item(i);
      if (tabElement != null) {
        if (hasInvalidChild(tabElement, doc, invalidNodesMap, errorMessageMap)) {
          break;
        }
      }
    }
  }

  private boolean hasInvalidChild(Element tabElement,
                                  Document doc,
                                  Map<Document, Set<Node>> invalidNodesMap,
                                  Map<Node, String> errorMessageMap) {
    NodeList children = tabElement.getChildNodes();
    for (int j = 0; j < children.getLength(); j++) {
      Node child = children.item(j);
      if (child instanceof Element childElement) {
        String tag = childElement.getTagName();
        if (TestlumNodeNamesBundle.message("node.open").equals(tag)) {
          if (Strings.isEmptyOrSpaces(childElement.getAttribute(TestlumAttributeNamesBundle.message("attribute.url")))) {
            addValidationError(doc, tabElement,invalidNodesMap, errorMessageMap, "Must have a non-empty 'url' attribute");
            return true;
          }
        }
      }
    }
    return false;
  }
}
