// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import com.intellij.openapi.util.text.Strings;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class XMLUtil {
  public static Node findParent(Node childNode, String parentName) {
    Node parentNode = childNode.getParentNode();
    if (parentNode == null) {
      return null;
    }
    else if (parentNode.getNodeName().equals(parentName)) {
      return parentNode;
    }
    else {
      return findParent(parentNode, parentName);
    }
  }

  public static Node findElementNodeByIndex(Node parent, int index) {
    NodeList nodes = parent.getChildNodes();
    for (int i = 0, a = 0; i < nodes.getLength(); i++) {
      Node node = nodes.item(i);
      if (node.getNodeType() == Node.ELEMENT_NODE) {
        if (a++ == index) {
          return node;
        }
      }
    }
    return null;
  }

  public static int findNodeIndex(Node parent, Node child) {
    return getChildElements(parent).indexOf(child);
  }

  /**
   * Searches for the first child node inside the {@code parentNode}
   * (and its children when {@code checkChildren} is {@code true})
   * which name MATCHES the specified {@code name}
   *
   * @param name          Name of the target child node to find
   * @param parentNode    Node in which search is performed
   * @param checkChildren Either to check node structure recursively or not
   * @return the first child node with name which matches specified {@code name} found inside the {@code parentNode}
   * or {@code null} if no child with specified name was found
   */
  public static Node findNodeByName(String name, Node parentNode, boolean checkChildren) {
    if (parentNode == null) {
      return null;
    }
    NodeList nodes = parentNode.getChildNodes();
    for (int i = 0; i < nodes.getLength(); i++) {
      Node node = nodes.item(i);
      if (node.getNodeName().matches(name)) {
        return node;
      }
      if (checkChildren && node.getChildNodes().getLength() > 0) {
        Node resultNode = findNodeByName(name, node, checkChildren);
        if (resultNode != null) {
          return resultNode;
        }
      }
    }
    return null;
  }

  public static List<Node> findNodesByName(String name, Node parentNode, boolean checkChildren) {
    List<Node> list = new ArrayList<>();
    NodeList nodes = parentNode.getChildNodes();
    for (int i = 0; i < nodes.getLength(); i++) {
      Node node = nodes.item(i);
      if (node.getNodeName().equals(name)) {
        list.add(node);
      }
      if (checkChildren && node.getChildNodes().getLength() > 0) {
        list.addAll(findNodesByName(name, node, true));
      }
    }
    return list;
  }

  public static List<Node> getElementNodes(Node node) {
    List<Node> list = new ArrayList<>();
    if (node == null) {
      return list;
    }
    NodeList nodes = node.getChildNodes();
    for (int i = 0; i < nodes.getLength(); i++) {
      if (nodes.item(i).getNodeType() == Node.ELEMENT_NODE) {
        list.add(nodes.item(i));
      }
    }
    return list;
  }

  public static void insertAfter(Node parent, Node refNode, Node newChild) {
    List<Node> nodes = getElementNodes(parent);
    int refNodeIndex = nodes.indexOf(refNode);
    if (refNodeIndex + 1 < nodes.size()) {
      Node nextNode = nodes.get(refNodeIndex + 1);
      parent.insertBefore(newChild, nextNode);
    }
    else {
      parent.appendChild(newChild);
    }
  }

  public static String getNodeAttributeValue(Node node, String attributeName) {
    if (node == null) {
      return "";
    }
    NamedNodeMap attributes = node.getAttributes();
    Node attributeNode = attributes.getNamedItem(attributeName);
    if (attributeNode != null) {
      return attributeNode.getNodeValue();
    }
    return "";
  }

  public static void setAttribute(Node node, String attributeName, String attributeValue) {
    ((Element)node).setAttribute(attributeName, attributeValue);
  }

  public static void removeAttribute(Node node, String attributeName) {
    ((Element)node).removeAttribute(attributeName);
  }

  public static boolean hasNodeAttribute(Node node, String attributeName) {
    return getNodeAttribute(node, attributeName, false) != null;
  }

  public static Node getNodeAttribute(Node node, String attributeName) {
    return getNodeAttribute(node, attributeName, false);
  }

  public static Node getNodeAttribute(Node node, String attributeName, boolean recursively) {
    NamedNodeMap attributes = node.getAttributes();
    Node attribute = attributes.getNamedItem(attributeName);
    if (attribute == null && recursively) {
      for (Node child : getElementNodes(node)) {
        return getNodeAttribute(child, attributeName, true);
      }
    }
    return attribute;
  }

  public static void copyNodeChildren(Node source, Node target, boolean deep) {
    NodeList childNodes = source.getChildNodes();
    for (int i = 0; i < childNodes.getLength(); i++) {
      target.appendChild(childNodes.item(i).cloneNode(deep));
    }
  }

  public static void removeNodeFromParent(Node removedElement) {
    Node parentNode = removedElement.getParentNode();
    Node nextNode = removedElement.getNextSibling();
    if (parentNode == null) {
      System.err.println("XMLUtil::removeNodeFromParent: parent node is null");
      return;
    }
    if (isNodeWhitespace(nextNode)) {
      parentNode.removeChild(nextNode);
    }
    parentNode.removeChild(removedElement);
  }

  public static void insertToParent(Node newElement, Element parentElement, int insertIndex) {
    Node nextNode = findElementNodeByIndex(parentElement, insertIndex);
    if (nextNode != null) {
      parentElement.insertBefore(newElement, nextNode);
    }
    else {
      parentElement.appendChild(newElement);
    }
  }

  public static Optional<Node> getFirstChildElement(Node parent) {
    Node child = parent.getFirstChild();
    while (child != null) {
      if (child.getNodeType() == Node.ELEMENT_NODE) {
        return Optional.of(child);
      }
      child = child.getNextSibling();
    }
    return Optional.empty();
  }

  public static List<Element> getChildElements(Node parentNode) {
    List<Element> list = new ArrayList<>();
    if (parentNode != null) {
      NodeList nodes = parentNode.getChildNodes();
      for (int i = 0; i < nodes.getLength(); i++) {
        Node node = nodes.item(i);
        if (node.getNodeType() == Node.ELEMENT_NODE) {
          list.add((Element)node);
        }
      }
    }
    return list;
  }

  /**
   * Searches for a target node with given name inside parent node
   * or creates such node if it does not exist
   *
   * @param parentNode     node in which target node search is performed
   * @param targetNodeName name of the node to perform search by
   * @return existing node with targetNodeName or newly created and appended node
   */
  public static Node getExistingNode(Node parentNode, String targetNodeName) {
    Node node = findNodeByName(targetNodeName, parentNode, false);
    if (node == null) {
      node = parentNode.getOwnerDocument().createElement(targetNodeName);
      parentNode.appendChild(node);
    }
    return node;
  }

  /**
   * Searches for a target node with given name inside parent node
   * or creates such node if it does not exist on position specified by index inside {@param parentNode}
   *
   * @param parentNode     node in which target node search is performed
   * @param targetNodeName name of the node to perform search by
   * @return existing node with targetNodeName or newly created and appended node
   */
  public static Node getExistingNodeAtIndex(Node parentNode, String targetNodeName, int index) {
    Node node = findNodeByName(targetNodeName, parentNode, false);
    if (node == null) {
      node = createChildAtIndex(parentNode, targetNodeName, index);
    }
    return node;
  }

  /**
   * Calculated index by iterating through children nodes to find a position by comparing REFERENCE
   *
   * @return index of the {@code childNode} inside parent {@code parentNode}
   */
  public static Optional<Integer> getChildNodeIndexBasedOnAliasAttribute(Node parentNode, Node childNode) {
    List<Element> childNodes = getChildElements(parentNode);
    for (int position = 0; position < childNodes.size(); position++) {
      if  (childNodes.get(position).getNodeType() == Node.ELEMENT_NODE) {
        if (childNodes.get(position) == childNode) {
          return Optional.of(position);
        }
      }
    }
    return Optional.empty();
  }

  public static Node createChildAtIndex(Node parentNode, String targetNodeName, int index) {
    Node node = parentNode.getOwnerDocument().createElement(targetNodeName);
    List<Element> children = getChildElements(parentNode);
    if (index < children.size()) {
      parentNode.insertBefore(node, children.get(index));
    }
    else {
      parentNode.appendChild(node);
    }
    return node;
  }

  /**
   * Creates DOM Document from passed XML file
   *
   * @param file file to parse XML from
   * @return DOM Document parsed from file
   * @throws ParserConfigurationException
   * @throws SAXException
   * @throws IOException
   */
  public static Document getDocument(File file) throws ParserConfigurationException, SAXException, IOException {
    DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
    return builder.parse(file);
  }

  public static boolean areNodeAttributesEqual(Node node1, Node node2) {
    if (node1.hasAttributes() != node2.hasAttributes()) {
      return false;
    }

    NamedNodeMap map1 = node1.getAttributes();
    NamedNodeMap map2 = node2.getAttributes();
    if (map1.getLength() != map2.getLength()) {
      return false;
    }

    for (int i = 0; i < map1.getLength(); i++) {
      Node n1 = map1.item(i);
      Node n2 = map2.getNamedItem(n1.getNodeName());
      if (n2 == null || !n1.getNodeName().equals(n2.getNodeName()) || !n1.getNodeValue().equals(n2.getNodeValue())) {
        return false;
      }
    }

    return true;
  }

  public static void removeAllChildren(Node parentElement) {
    NodeList childNodes = parentElement.getChildNodes();
    for (int i = childNodes.getLength() - 1; i >= 0; i--) {
      parentElement.removeChild(childNodes.item(i));
    }
  }

  public static String findSubTagByNameOrGetFirstChild(Node xmlTreeNode, List<String> subTags) {
    return subTags.stream()
      .filter(tag -> findNodeByName(tag, xmlTreeNode, false) != null)
      .findFirst()
      .orElse(subTags.get(0));
  }

  /**
   * A method that traverses through all the childNodes of {@link Node} and returns next {@link Node}
   *
   * @param parentNode     a provided {@link Node}
   * @param particularNode {@link Node} that will be compared and position returned after it
   * @return {@link Node} after particularNode
   */
  public static Node getNextNodeAfterParticularNode(Node parentNode, Node particularNode) {
    Node insertPosition = null;
    NodeList childrenNodes = parentNode.getChildNodes();
    for (int i = 0; i < childrenNodes.getLength(); i++) {
      Node current = childrenNodes.item(i);
      if (current.getNodeType() != Node.ELEMENT_NODE) {
        continue;
      }
      if (particularNode == current && i + 1 < childrenNodes.getLength()) {
        insertPosition = childrenNodes.item(i + 1);
        break;
      }
    }
    return insertPosition;
  }

  /**
   * Searches for a node in specified {@code document} which is equal to {@code refNode}.
   * Equality is considered as positive when all conditions described in {@link XMLUtil#areNodesEqual}
   * are met.
   * Searching is performed starting from root element of {@code document} and iterates through its child elements recursively
   *
   * @param refNode  Reference node which properties should be equal (not full equality, see {@link XMLUtil#areNodesEqual}
   * @param document Document where desired node should be found
   * @return Node which belongs to {@code document} and is equal (in terms of context) to {@code refNode}
   */
  public static Node findEqualNode(Node refNode, Document document) {
    List<Integer> positions = getNodeFullPath(refNode);
    Collections.reverse(positions);
    Node node = document.getDocumentElement();
    for (int position : positions) {
      if (node == null) return null;
      List<Node> elementNodes = getElementNodes(node);
      if (position < 0 || position >= elementNodes.size()) {
        return null;
      }
      node = elementNodes.get(position);
    }
    if (node == null || !areNodeChildrenEqual(node, refNode) || !areNodeAttributesEqual(node, refNode)) {
      return null;
    }
    return node;
  }

  public static boolean areNodeChildrenEqual(Node n1, Node n2) {
    List<Node> n1Nodes = getElementNodes(n1);
    List<Node> n2Nodes = getElementNodes(n2);
    if (n1Nodes.size() != n2Nodes.size()) {
      return false;
    }

    for (int i = 0; i < n1Nodes.size(); i++) {
      Node n1Child = n1Nodes.get(i);
      Node n2Child = n2Nodes.get(i);
      if (!areNodesEqual(n1Child, n2Child)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Tests whether two nodes are equal.
   * Two nodes are equal if and only if the following conditions are satisfied:
   * <li>Both nodes have equal {@code nodeName}, {@code nodeValue}</li>
   * <li>All attributes of passed nodes are equal</li>
   * <li>All child nodes of passed nodes are equal</li>
   * <li>Both nodes have equal tree path. It means they are situated on the same positions in parent-child hierarchy</li>
   *
   * <p>
   * <b>IMPORTANT!</b> Not the same as {@link Node#isEqualNode}. The method checks semantic equality,
   * so some not crucial properties are omitted. In other words equality relies on nodes'
   * contexts. For full equality use {@link Node#isEqualNode}.
   *
   * @param n1 First node to compare equality with
   * @param n2 Second node to compare equality with
   * @return Returns {@code true} if the nodes are equal, {@code false} otherwise.
   * @see Node#isEqualNode(Node)
   */
  public static boolean areNodesEqual(Node n1, Node n2) {
    if (areStringsDifferent(n1.getNodeName(), n2.getNodeName()) || areStringsDifferent(n1.getNodeValue(), n2.getNodeValue())) {
      return false;
    }
    if (!areNodeAttributesEqual(n1, n2) || !areNodeChildrenEqual(n1, n2)) {
      return false;
    }
    List<Integer> n1Path = getNodeFullPath(n1);
    List<Integer> n2Path = getNodeFullPath(n2);
    if (!n1Path.equals(n2Path)) {
      return false;
    }
    return true;
  }

  public static void removeNodeIfNewLine(Node node) {
    if (node != null &&
        node.getNodeType() == Node.TEXT_NODE &&
        node.getTextContent().trim().isEmpty()) {
      removeNodeFromParent(node);
    }
  }

  private static boolean areStringsDifferent(String str1, String str2) {
    return !Strings.areSameInstance(str1, str2) && !str1.equals(str2);
  }

  private static List<Integer> getNodeFullPath(Node node) {
    List<Integer> fullPath = new ArrayList<>();
    while (node.getParentNode() != null && node.getParentNode() instanceof Element) {
      Node parentNode = node.getParentNode();
      fullPath.add(findNodeIndex(parentNode, node));
      node = parentNode;
    }
    return fullPath;
  }

  public static boolean isNodeWhitespace(Node node) {
    if (node == null) {
      return false;
    }

    if (node.getNodeType() == Node.TEXT_NODE) {
      String textNodeValue = node.getNodeValue();
      return textNodeValue != null && textNodeValue.isBlank();
    }
    return false;
  }

  public static void removeAllAttributes(Node node) {
    if (node.hasAttributes() && node instanceof Element element) {
      NamedNodeMap attributes = node.getAttributes();
      while (attributes.getLength() > 0) {
        String attributeName = attributes.item(0).getNodeName();
        element.removeAttribute(attributeName);
      }
    }
  }


  public static void insertNodeBeforeComment(Document document, Element newNode) {
    Node root = document.getDocumentElement();
    NodeList children = root.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (child.getNodeType() == Node.COMMENT_NODE) {
        root.insertBefore(newNode, child);
        return;
      }
    }
    root.appendChild(newNode);
  }

  public static List<Element> getNodesWithAttribute(String xmlNodeName, String attributeName, Document document) {
    if (document != null && document.getDocumentElement() != null) {
      return findNodesByName(xmlNodeName, document.getDocumentElement(), true).stream()
        .filter(Element.class::isInstance)
        .map(Element.class::cast)
        .filter(node -> node.hasAttribute(attributeName))
        .toList();
    }
    return Collections.emptyList();
  }

  public static Element copyElementWithNewName(Element oldElement, String newTagName) {
    Document document = oldElement.getOwnerDocument();
    Element newElement = document.createElement(newTagName);

    NamedNodeMap attributes = oldElement.getAttributes();
    for (int i = 0; i < attributes.getLength(); i++) {
      Node attr = attributes.item(i);
      newElement.setAttribute(attr.getNodeName(), attr.getNodeValue());
    }

    NodeList children = oldElement.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node clonedChild = children.item(i).cloneNode(true);
      newElement.appendChild(clonedChild);
    }

    return newElement;
  }
}
