// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.bodyManager;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.AbstractNodeValueManager;
import org.w3c.dom.Attr;
import org.w3c.dom.Node;


public class BodyNodeValueManager extends AbstractNodeValueManager {

  private static final String BODY_NODE_NAME = "file";
  private static final BodyNodeValueManager INSTANCE = new BodyNodeValueManager();

  public static BodyNodeValueManager getInstance() {
    return INSTANCE;
  }

  @Override
  public void updateNodesValues(Node xmlRootNode) {
    BodyFileUtil.getNodesContainingBodyFile(xmlRootNode).forEach(node -> {
      Node fileAttribute = XMLUtil.getNodeAttribute(node, BODY_NODE_NAME, true);
      Node fileNode = XMLUtil.findNodeByName(BODY_NODE_NAME, node, true);
      if (fileNode != null) {
        updateChildNodeValue(fileNode);
      }
      else if (fileAttribute instanceof Attr) {
        updateNodeAttribute(fileAttribute);
      }
      else if (BodyFileUtil.isFileAttribute(node)) {
        XMLUtil.setAttribute(node, BODY_NODE_NAME, null);
        fileAttribute = XMLUtil.getNodeAttribute(node, BODY_NODE_NAME, true);
        updateNodeAttribute(fileAttribute);
      }
    });
  }

  @Override
  protected String getNodeValue(int stepNumber) {
    return BodyFileUtil.getFormattedBodyFileName(stepNumber);
  }
}
