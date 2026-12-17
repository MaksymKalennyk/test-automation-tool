// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event;

import org.w3c.dom.Node;

import javax.swing.tree.DefaultMutableTreeNode;

public class NodeMovedEvent extends XmlPreviewTreeEvent{
  private final Node oldNode;
  private final Node newNode;
  private final DefaultMutableTreeNode oldUiNode;
  private final DefaultMutableTreeNode newUiNode;

  public NodeMovedEvent(Node oldNode,
                        Node newNode,
                        DefaultMutableTreeNode oldUiNode,
                        DefaultMutableTreeNode newUiNode) {
    this.oldNode = oldNode;
    this.newNode = newNode;
    this.oldUiNode = oldUiNode;
    this.newUiNode = newUiNode;
  }

  public Node getNewNode() {
    return newNode;
  }

  public Node getOldNode() {
    return oldNode;
  }

  public DefaultMutableTreeNode getOldUiNode() {
    return oldUiNode;
  }

  public DefaultMutableTreeNode getNewUiNode() {
    return newUiNode;
  }
}
