// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.linkTracker;

import org.w3c.dom.Node;

import java.util.ArrayList;
import java.util.List;

public final class LinkTrackerPathUtil {

  public static List<PathSegment> buildPath(final Node node) {
    List<PathSegment> path = new ArrayList<>();
    Node current = node;
    while (current != null && current.getParentNode() != null && current.getNodeType() == Node.ELEMENT_NODE) {
      Node parent = current.getParentNode();
      if (parent.getNodeType() != Node.ELEMENT_NODE) {
        break;
      }
      int index = getSiblingIndex(current);
      path.add(0, new PathSegment(current.getNodeName(), index));
      current = parent;
    }
    return path;
  }

  private static int getSiblingIndex(final Node node) {
    Node parent = node.getParentNode();
    String name = node.getNodeName();
    int index = 0;
    Node currentSibling = parent.getFirstChild();
    while (currentSibling != null) {
      if (currentSibling == node) {
        return index;
      }
      if (currentSibling.getNodeType() == Node.ELEMENT_NODE && name.equals(currentSibling.getNodeName())) {
        index++;
      }
      currentSibling = currentSibling.getNextSibling();
    }
    return index;
  }

  public static List<PathSegment> shiftPathAfterDeletion(final List<PathSegment> linkedPath, final List<PathSegment> deletedPath) {
    if (linkedPath.size() < deletedPath.size()) {
      return linkedPath;
    }

    int deletedDepth = deletedPath.size() - 1;
    for (int i = 0; i < deletedDepth; i++) {
      if (!linkedPath.get(i).equals(deletedPath.get(i))) {
        return linkedPath;
      }
    }

    PathSegment deletedSeg = deletedPath.get(deletedDepth);
    PathSegment linkedSeg = linkedPath.get(deletedDepth);

    if (!linkedSeg.tagName().equals(deletedSeg.tagName())) {
      return linkedPath;
    }
    if (linkedSeg.index() == deletedSeg.index()) {
      return null;
    }
    if (linkedSeg.index() < deletedSeg.index()) {
      return linkedPath;
    }

    List<PathSegment> shifted = new ArrayList<>(linkedPath);
    shifted.set(deletedDepth, new PathSegment(linkedSeg.tagName(), linkedSeg.index() - 1));
    return shifted;
  }

}
