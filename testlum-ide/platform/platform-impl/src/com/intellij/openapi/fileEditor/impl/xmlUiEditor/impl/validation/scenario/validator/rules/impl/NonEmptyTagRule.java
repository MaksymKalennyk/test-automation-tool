// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.Map;
import java.util.Set;

public class NonEmptyTagRule implements XmlValidationRule {

  @Override
  public void validate(Document doc, Document normalizedDocument, Map<Document, Set<Node>> invalidNodesMap, Map<Node, String> errorMessageMap) {
    if (doc == null) return;
    Node settingsTag = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.settings")).item(0);
    Node tagNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.tags"), settingsTag, false);
    if (tagNode != null) {
      String content = tagNode.getTextContent().trim();
      if (!content.isEmpty()) {
        return;
      }
    }
    addValidationError(doc, settingsTag, invalidNodesMap, errorMessageMap,
                       "At least one tag should be present");
  }
}
