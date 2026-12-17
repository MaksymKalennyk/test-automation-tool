// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event;

import org.w3c.dom.Node;

import javax.swing.tree.DefaultMutableTreeNode;

public class BeforeNodeRemovedEvent extends XmlPreviewTreeEvent {
  private final DefaultMutableTreeNode uiNode;
  private final Node xmlNode;

  public BeforeNodeRemovedEvent(DefaultMutableTreeNode uiNode, Node xmlNode) {
    this.uiNode = uiNode;
    this.xmlNode = xmlNode;
  }

  public DefaultMutableTreeNode getUiNode() {
    return uiNode;
  }

  public Node getXmlNode() {
    return xmlNode;
  }
}
