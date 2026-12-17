// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.util.text.Strings;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Map;
import java.util.Set;

public class NonEmptyShellCommandRule implements XmlValidationRule {

  @Override
  public void validate(Document doc,
                       Document normalizedDocument,
                       Map<Document, Set<Node>> invalidNodesMap,
                       Map<Node, String> errorMessageMap) {
    if (doc == null) return;
    NodeList shellNodes = doc.getElementsByTagName("shell");
    for (int i = 0; i < shellNodes.getLength(); i++) {
      Element shellElement = (Element)shellNodes.item(i);
      if (shellElement != null) {
        if (hasInvalidChild(shellElement, doc, invalidNodesMap, errorMessageMap)) {
          break;
        }
      }
    }
  }

  private boolean hasInvalidChild(Element shellNode,
                                  Document doc,
                                  Map<Document, Set<Node>> invalidNodesMap,
                                  Map<Node, String> errorMessageMap) {
    NodeList children = shellNode.getChildNodes();
    int shellElementCount = 0;
    for (int j = 0; j < children.getLength(); j++) {
      Node child = children.item(j);
      if (child instanceof Element childElement) {
        shellElementCount++;
        String tagName = childElement.getTagName();
        Map<String, String> tagToErrorMessage = Map.of(
          TestlumNodeNamesBundle.message("node.shellCommand"), "Tag 'shellCommand' cannot be empty",
          TestlumNodeNamesBundle.message("node.shellFile"), "Tag 'shellFile' cannot be empty"
        );
        String errorMessage = tagToErrorMessage.get(tagName);
        if (errorMessage != null && Strings.isEmptyOrSpaces(child.getTextContent())) {
          addValidationError(doc, shellNode, invalidNodesMap, errorMessageMap, errorMessage);
          return true;
        }
      }
    }
    if (shellElementCount == 0) {
      addValidationError(doc, shellNode, invalidNodesMap, errorMessageMap, "Shell tag should have at least one child");
      return true;
    }
    return false;
  }
}
