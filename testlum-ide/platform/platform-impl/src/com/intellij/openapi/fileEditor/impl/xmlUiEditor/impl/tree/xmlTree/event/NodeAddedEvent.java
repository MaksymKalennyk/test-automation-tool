// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event;

import org.w3c.dom.Node;

import javax.swing.tree.DefaultMutableTreeNode;

public class NodeAddedEvent extends XmlPreviewTreeEvent{
  private final Node addedNode;
  private final DefaultMutableTreeNode uiNode;

  public NodeAddedEvent(Node addedNode, DefaultMutableTreeNode node) {
    this.addedNode = addedNode;
    uiNode = node;
  }

  public Node getAddedNode() {
    return addedNode;
  }

  public DefaultMutableTreeNode getUiNode() {
    return uiNode;
  }
}
