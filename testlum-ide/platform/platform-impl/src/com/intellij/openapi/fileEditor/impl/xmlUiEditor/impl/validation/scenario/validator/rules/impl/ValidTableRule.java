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
import java.util.regex.Pattern;

public class ValidTableRule implements XmlValidationRule {

  private static final Pattern HEADER_NAME_PATTERN = Pattern.compile("([a-zA-Z\\-]+)|\\{\\{.+}}");

  private static final Set<String> ROOT_REQUEST_NODES = Set.of(
    TestlumNodeNamesBundle.message("node.graphql"),
    TestlumNodeNamesBundle.message("node.elasticsearch"),
    TestlumNodeNamesBundle.message("node.http"),
    TestlumNodeNamesBundle.message("node.sendgrid")
  );

  @Override
  public void validate(Document doc,
                       Document normalizedDocument,
                       Map<Document, Set<Node>> invalidNodesMap,
                       Map<Node, String> errorMessageMap) {

    NodeList headerNodes = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.header"));
    for (int i = 0; i < headerNodes.getLength(); i++) {
      Node headerNode = headerNodes.item(i);
      NamedNodeMap attrs = headerNode.getAttributes();
      Node nameAttr = attrs.getNamedItem(TestlumAttributeNamesBundle.message("attribute.name"));
      if (nameAttr == null || !isValidHeaderName(nameAttr.getNodeValue())) {
        Node parentRoot = findRootRequestNode(headerNode);
        addValidationError(doc, parentRoot, invalidNodesMap, errorMessageMap, "Header 'name' must match [a-zA-Z\\-]+ or {{variable}}");
      }
    }
  }

  private boolean isValidHeaderName(String name) {
    if (name == null || name.isBlank()) return false;
    return HEADER_NAME_PATTERN.matcher(name).matches();
  }

  private Node findRootRequestNode(Node node) {
    while (node != null) {
      String name = node.getNodeName();
      if (ROOT_REQUEST_NODES.contains(name)) {
        return node;
      }
      node = node.getParentNode();
    }
    return null;
  }
}
