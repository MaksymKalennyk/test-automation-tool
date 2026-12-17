// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import org.w3c.dom.Attr;
import org.w3c.dom.Node;

public abstract class AbstractNodeValueManager {

  protected abstract void updateNodesValues(Node xmlRootNode);

  protected abstract String getNodeValue(int stepNumber);

  protected void updateNodeAttribute(Node fileAttribute) {
    Node tagNode = ((Attr)fileAttribute).getOwnerElement();
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.tryFindNodeNumberMetadataByHierarchy(tagNode);
    if (metadata != null) {
      int stepNumber = metadata.stepNumber();
      if (!String.valueOf(stepNumber).equals(fileAttribute.getTextContent())) {
        fileAttribute.setNodeValue(getNodeValue(stepNumber));
      }
    }
  }

  protected void updateChildNodeValue(Node fileNode) {
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.tryFindNodeNumberMetadataByHierarchy(fileNode);
    if (metadata != null) {
      int stepNumber = metadata.stepNumber();
      if (!String.valueOf(stepNumber).equals(fileNode.getTextContent())) {
        fileNode.setTextContent(getNodeValue(stepNumber));
      }
    }
  }
}
