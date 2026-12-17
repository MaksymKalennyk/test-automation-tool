// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.LinkedList;
import java.util.List;

public final class XmlNodePathBuilder {

  public static Node resolveLiveNode(Document liveDocument, Node node) {
    if (liveDocument == null) {
      return null;
    }
    if (node.getOwnerDocument() == liveDocument) {
      return node;
    }
    return findNodeByPath(liveDocument, buildNodePath(node));
  }

  public static List<Integer> buildNodePath(final Node node) {
    LinkedList<Integer> path = new LinkedList<>();
    Node current = node;
    while (current instanceof Element && current.getParentNode() != null) {
      Node parent = current.getParentNode();
      int elementIndex = 0;
      NodeList siblings = parent.getChildNodes();
      for (int i = 0; i < siblings.getLength(); i++) {
        Node sibling = siblings.item(i);
        if (!(sibling instanceof Element)) {
          continue;
        }
        if (sibling == current) {
          path.addFirst(elementIndex);
          break;
        }
        elementIndex++;
      }
      current = parent;
    }
    return path;
  }

  public static Node findNodeByPath(final Document document, final List<Integer> path) {
    if (document == null || document.getDocumentElement() == null) {
      return null;
    }
    Node current = document.getDocumentElement();
    if (path.isEmpty()) {
      return current;
    }
    int startIndex = !path.isEmpty() ? 1 : 0;
    for (int i = startIndex; i < path.size(); i++) {
      int targetIndex = path.get(i);
      int elementIndex = 0;
      NodeList children = current.getChildNodes();
      Node next = null;
      for (int j = 0; j < children.getLength(); j++) {
        Node child = children.item(j);
        if (!(child instanceof Element)) {
          continue;
        }
        if (elementIndex == targetIndex) {
          next = child;
          break;
        }
        elementIndex++;
      }
      if (next == null) {
        return null;
      }
      current = next;
    }
    return current;
  }
}
