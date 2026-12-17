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

public class HttpBodyRule implements XmlValidationRule {

  @Override
  public void validate(Document doc,
                       Document normamizedDocument,
                       Map<Document, Set<Node>> invalidNodesMap,
                       Map<Node, String> errorMessageMap) {
    NodeList elasticNodes = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.elasticsearch"));
    for (int i = 0; i < elasticNodes.getLength(); i++) {
      Node elasticNode = elasticNodes.item(i);
      validateElasticNode(elasticNode, doc, invalidNodesMap, errorMessageMap);
    }
  }

  private void validateElasticNode(Node elasticNode,
                                   Document doc,
                                   Map<Document, Set<Node>> invalidNodesMap,
                                   Map<Node, String> errorMessageMap) {
    NodeList children = elasticNode.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (isElement(child, TestlumNodeNamesBundle.message("node.post")) ||
          isElement(child, TestlumNodeNamesBundle.message("node.put"))) {
        validatePostOrPut(child, doc, invalidNodesMap, errorMessageMap);
      }
    }
  }

  private void validatePostOrPut(Node postOrPutNode,
                                 Document doc,
                                 Map<Document, Set<Node>> invalidNodesMap,
                                 Map<Node, String> errorMessageMap) {
    NodeList children = postOrPutNode.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (isElement(child, TestlumNodeNamesBundle.message("node.body"))) {
        validateBody(child, doc, invalidNodesMap, errorMessageMap);
      }
    }
  }

  private void validateBody(Node bodyNode,
                            Document doc,
                            Map<Document, Set<Node>> invalidNodesMap,
                            Map<Node, String> errorMessageMap) {
    NodeList children = bodyNode.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (isElement(child, TestlumNodeNamesBundle.message("node.multipart"))) {
        validateMultipart(child, doc, invalidNodesMap, errorMessageMap);
      }
      if (isElement(child, TestlumNodeNamesBundle.message("node.param"))) {
        validateParamInBody(child, doc, invalidNodesMap, errorMessageMap);
      }
    }
  }

  private void validateMultipart(Node multipartNode,
                                 Document doc,
                                 Map<Document, Set<Node>> invalidNodesMap,
                                 Map<Node, String> errorMessageMap) {
    NodeList children = multipartNode.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (isElement(child, TestlumNodeNamesBundle.message("node.param"))) {
        validateParamInMultipart(child, doc, invalidNodesMap, errorMessageMap);
      } else if (isElement(child, TestlumNodeNamesBundle.message("node.file"))) {
        validateFileInMultipart(child, doc, invalidNodesMap, errorMessageMap);
      }
    }
  }

  private void validateParamInMultipart(Node paramNode,
                                        Document doc,
                                        Map<Document, Set<Node>> invalidNodesMap,
                                        Map<Node, String> errorMessageMap) {
    NamedNodeMap attributes = paramNode.getAttributes();
    Node data = attributes.getNamedItem(TestlumAttributeNamesBundle.message("attribute.data"));
    Node name = attributes.getNamedItem(TestlumAttributeNamesBundle.message("attribute.name"));
    if (data == null || data.getNodeValue().isBlank()) {
      addValidationError(doc, paramNode, invalidNodesMap,
                         errorMessageMap, "Attribute 'data' in <param> must not be empty");
    }
    if (name == null || name.getNodeValue().isBlank()) {
      addValidationError(doc, paramNode, invalidNodesMap,
                         errorMessageMap, "Attribute 'name' in <param> must not be empty");
    }
  }

  private void validateFileInMultipart(Node fileNode,
                                       Document doc,
                                       Map<Document, Set<Node>> invalidNodesMap,
                                       Map<Node, String> errorMessageMap) {
    NamedNodeMap attributes = fileNode.getAttributes();
    Node fileName = attributes.getNamedItem(TestlumAttributeNamesBundle.message("attribute.fileName"));
    Node name = attributes.getNamedItem(TestlumAttributeNamesBundle.message("attribute.name"));
    if (fileName == null || fileName.getNodeValue().isBlank()) {
      addValidationError(doc, fileNode, invalidNodesMap,
                         errorMessageMap, "Attribute 'fileName' in <file> must not be empty");
    }
    if (name == null || name.getNodeValue().isBlank()) {
      addValidationError(doc, fileNode, invalidNodesMap,
                         errorMessageMap, "Attribute 'name' in <file> must not be empty");
    }
  }

  private void validateParamInBody(Node paramNode,
                                   Document doc,
                                   Map<Document, Set<Node>> invalidNodesMap,
                                   Map<Node, String> errorMessageMap) {
    NamedNodeMap attributes = paramNode.getAttributes();
    Node data = attributes.getNamedItem(TestlumAttributeNamesBundle.message("attribute.data"));
    Node name = attributes.getNamedItem(TestlumAttributeNamesBundle.message("attribute.name"));
    if (data == null || data.getNodeValue().isBlank()) {
      addValidationError(doc, paramNode, invalidNodesMap,
                         errorMessageMap, "Attribute 'data' in <param> must not be empty");
    }
    if (name == null || name.getNodeValue().isBlank()) {
      addValidationError(doc, paramNode, invalidNodesMap,
                         errorMessageMap, "Attribute 'name' in <param> must not be empty");
    }
  }


  private boolean isElement(Node node, String name) {
    return node.getNodeType() == Node.ELEMENT_NODE && name.equals(node.getNodeName());
  }

}
