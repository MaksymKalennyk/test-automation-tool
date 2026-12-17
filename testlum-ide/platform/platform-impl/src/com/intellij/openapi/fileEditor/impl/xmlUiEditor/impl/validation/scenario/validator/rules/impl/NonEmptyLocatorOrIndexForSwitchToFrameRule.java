// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Map;
import java.util.Set;

public class NonEmptyLocatorOrIndexForSwitchToFrameRule implements XmlValidationRule {

  @Override
  public void validate(Document doc, Document normalizedDocument, Map<Document, Set<Node>> invalidNodesMap, Map<Node, String> errorMessageMap) {
    if (doc == null) return;
    NodeList switchToFrameNodes = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.switchToFrame"));
    for (int i = 0; i < switchToFrameNodes.getLength(); i++) {
      Element switchToFrameElement = (Element) switchToFrameNodes.item(i);
      if (switchToFrameElement != null) {
        boolean isLocatorAttributePresent = switchToFrameElement.hasAttribute(TestlumAttributeNamesBundle.message("locator.attribute"));
        boolean isIndexAttributePresent = switchToFrameElement.hasAttribute(TestlumAttributeNamesBundle.message("attribute.index"));
        if (!isLocatorAttributePresent && !isIndexAttributePresent) {
          errorMessageMap.put(switchToFrameElement, "Locator should be provided");
        } else if (isIndexAttributePresent && switchToFrameElement.getAttribute(TestlumAttributeNamesBundle.message("attribute.index")).trim().isEmpty()) {
          errorMessageMap.put(switchToFrameElement, "Index cannot be empty");
        } else {
          continue;
        }
        invalidNodesMap.get(doc).add(switchToFrameElement);
      }
    }
  }
}
