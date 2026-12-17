// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event;

import javax.swing.tree.DefaultMutableTreeNode;

public class NodeDoubleClickedEvent extends XmlPreviewTreeEvent {
  private final DefaultMutableTreeNode node;

  public NodeDoubleClickedEvent(DefaultMutableTreeNode node) {
    this.node = node;
  }

  public DefaultMutableTreeNode getNode() {
    return node;
  }
}
