// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event;

import javax.swing.tree.DefaultMutableTreeNode;

public class NodeSelectedEvent extends XmlPreviewTreeEvent {

  private final DefaultMutableTreeNode selectedNode;

  public NodeSelectedEvent(DefaultMutableTreeNode node) {
    this.selectedNode = node;
  }

  public DefaultMutableTreeNode getSelectedNode() {
    return selectedNode;
  }
}
