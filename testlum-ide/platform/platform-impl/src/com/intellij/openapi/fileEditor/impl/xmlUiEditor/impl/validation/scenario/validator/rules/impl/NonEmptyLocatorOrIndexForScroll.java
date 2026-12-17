// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Map;
import java.util.Set;

public class NonEmptyLocatorOrIndexForScroll implements XmlValidationRule {

  @Override
  public void validate(Document doc, Document normalizedDocument,
                       Map<Document, Set<Node>> invalidNodesMap,
                       Map<Node, String> errorMessageMap) {
    if (doc == null) return;
    NodeList scrollNodes = doc.getElementsByTagName("scroll");
    for (int i = 0; i < scrollNodes.getLength(); i++) {
      Element scrollElement = (Element) scrollNodes.item(i);
      if (scrollElement != null) {
        validateScrollElement(scrollElement, doc, invalidNodesMap, errorMessageMap);
      }
    }
  }

  private void validateScrollElement(Element scrollElement,
                                     Document doc,
                                     Map<Document, Set<Node>> invalidNodesMap,
                                     Map<Node, String> errorMessageMap) {
    String type = scrollElement.getAttribute(TestlumAttributeNamesBundle.message("attribute.type"));
    boolean hasValue = hasNonEmptyAttribute(scrollElement, TestlumAttributeNamesBundle.message("attribute.value"));
    boolean hasLocator = hasNonEmptyAttribute(scrollElement, TestlumAttributeNamesBundle.message("locator.attribute"));

    if (TestlumAttributeNamesBundle.message("attribute.inner").equals(type)) {
      if (!hasValue && !hasLocator) {
        addValidationError(doc, scrollElement, invalidNodesMap, errorMessageMap,
                 "Both 'value' and 'locator' should be provided for inner scroll");
      } else if (!hasValue) {
        addValidationError(doc, scrollElement, invalidNodesMap, errorMessageMap,
                 "'value' should be provided for inner scroll");
      } else if (!hasLocator) {
        addValidationError(doc, scrollElement, invalidNodesMap, errorMessageMap,
                 "'locator' should be provided for inner scroll");
      }
    } else if (TestlumAttributeNamesBundle.message("attribute.page").equals(type)) {
      if (!hasValue) {
        addValidationError(doc, scrollElement, invalidNodesMap, errorMessageMap,
                 "'value' should be provided for page scroll");
      }
    }
  }

  private boolean hasNonEmptyAttribute(Element element, String attributeName) {
    return element.hasAttribute(attributeName) && !element.getAttribute(attributeName).trim().isEmpty();
  }
}
