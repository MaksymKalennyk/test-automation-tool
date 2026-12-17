// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.contextAwareParser;

import org.w3c.dom.Node;

public class SuggestionDomUtils {
  public static boolean isDescendant(Node root, Node potentialDescendant) {
    if (root == null || potentialDescendant == null) return false;
    Node child = root.getFirstChild();
    while (child != null) {
      if (child.isSameNode(potentialDescendant)) {
        return true;
      }
      if (isDescendant(child, potentialDescendant)) {
        return true;
      }
      child = child.getNextSibling();
    }
    return false;
  }

  public static boolean isNodePositionBefore(Node nodeA, Node nodeB) {
    if (nodeA == null || nodeB == null) {
      return false;
    }
    if(nodeA == nodeB) {
      return false;
    }
    short result = nodeA.compareDocumentPosition(nodeB);
    return (result & Node.DOCUMENT_POSITION_PRECEDING) == 0;
  }
}
