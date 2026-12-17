// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules;

import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.Map;
import java.util.Set;


public interface XmlValidationRule {
  void validate(Document doc, Document normamizedDocument,
                Map<Document, Set<Node>> invalidNodesMap,
                Map<Node, String> errorMessageMap);

  default void addValidationError(Document doc, Node node,
                                  Map<Document, Set<Node>> invalidNodesMap,
                                  Map<Node, String> errorMessageMap,
                                  String message) {
    errorMessageMap.put(node, message);
    invalidNodesMap.get(doc).add(node);
  }
}
