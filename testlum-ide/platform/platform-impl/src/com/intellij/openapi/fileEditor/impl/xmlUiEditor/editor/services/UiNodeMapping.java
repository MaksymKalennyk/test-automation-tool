// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services;

import org.w3c.dom.Element;

import javax.swing.tree.DefaultMutableTreeNode;
import java.util.HashMap;
import java.util.Map;

public final class UiNodeMapping {

  private final Map<DefaultMutableTreeNode, Element> uiNodeToDocumentNodeMap = new HashMap<>();

  public Element get(DefaultMutableTreeNode uiNode) {
    return uiNodeToDocumentNodeMap.get(uiNode);
  }

  public Element remove(DefaultMutableTreeNode uiNode) {
    return uiNodeToDocumentNodeMap.remove(uiNode);
  }

  public void put(DefaultMutableTreeNode uiNode, Element xmlNode) {
    uiNodeToDocumentNodeMap.put(uiNode, xmlNode);
  }

  public Map<DefaultMutableTreeNode, Element> raw() {
    return uiNodeToDocumentNodeMap;
  }

  public void clear() {
    uiNodeToDocumentNodeMap.clear();
  }
}