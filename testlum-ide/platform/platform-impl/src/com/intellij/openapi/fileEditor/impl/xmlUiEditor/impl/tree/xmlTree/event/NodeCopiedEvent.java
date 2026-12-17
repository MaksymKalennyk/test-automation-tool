// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event;

import org.w3c.dom.Node;

import javax.swing.tree.DefaultMutableTreeNode;

public class NodeCopiedEvent extends XmlPreviewTreeEvent{
  private final Node sourceNode;
  private final Node newNode;
  private final DefaultMutableTreeNode newUiNode;

  public NodeCopiedEvent(Node sourceNode,
                         Node newNode,
                         DefaultMutableTreeNode newUiNode) {
    this.sourceNode = sourceNode;
    this.newNode = newNode;
    this.newUiNode = newUiNode;
  }

  public Node getNewNode() {
    return newNode;
  }

  public Node getSourceNode() {
    return sourceNode;
  }

  public DefaultMutableTreeNode getNewUiNode() {
    return newUiNode;
  }
}
