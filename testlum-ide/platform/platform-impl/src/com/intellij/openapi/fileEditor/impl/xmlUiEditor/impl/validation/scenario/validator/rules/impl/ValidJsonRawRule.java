// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.util.text.Strings;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.apache.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Map;
import java.util.Set;

public class ValidJsonRawRule implements XmlValidationRule {
  private static final Logger log = Logger.getLogger(ValidJsonRawRule.class);

  @Override
  public void validate(Document doc,
                       Document normamizedDocument,
                       Map<Document, Set<Node>> invalidNodesMap,
                       Map<Node, String> errorMessageMap) {
    if (doc == null) return;

    validateMessagingNode(doc, invalidNodesMap, errorMessageMap, doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.send")), TestlumNodeNamesBundle.message("node.value"));
    validateMessagingNode(doc, invalidNodesMap, errorMessageMap, doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.receive")), TestlumNodeNamesBundle.message("node.value"));
    validateMessagingNode(doc, invalidNodesMap, errorMessageMap, doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.send")), TestlumNodeNamesBundle.message("node.message"));
    validateMessagingNode(doc, invalidNodesMap, errorMessageMap, doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.receive")), TestlumNodeNamesBundle.message("node.message"));
    validateMessagingNode(doc, invalidNodesMap, errorMessageMap, doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.body")), TestlumNodeNamesBundle.message("node.raw"));
  }

  private void validateMessagingNode(Document doc,
                         Map<Document, Set<Node>> invalidNodesMap,
                         Map<Node, String> errorMessageMap,
                         NodeList messagingNodes, String rawNodeName) {
    for (int i = 0; i < messagingNodes.getLength(); i++) {
      Element messagingElement = (Element) messagingNodes.item(i);
      if (messagingElement != null) {
        Node rawNode = XMLUtil.findNodeByName(rawNodeName, messagingElement, false);
        if (rawNode != null) {
          String jsonError = getRawError(rawNode.getTextContent());
          if (jsonError != null) {
            addValidationError(doc, messagingElement, invalidNodesMap, errorMessageMap, jsonError);
          }
        }
      }
    }
  }

  private String getRawError(String rawContent){
    if (Strings.isEmptyOrSpaces(rawContent)) {
      return "Value cannot be empty";
    }
    ObjectMapper mapper = new ObjectMapper();
    try {
      mapper.readTree(rawContent);
    } catch (JsonParseException e) {
      return e.getMessage();
    } catch (Exception e) {
      log.error(e);
    }
    return null;
  }
}