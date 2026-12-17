// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.expectedManager;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.AbstractNodeValueManager;
import org.w3c.dom.Attr;
import org.w3c.dom.Node;

public class ExpectedNodeValueManager extends AbstractNodeValueManager {

  private static final String EXPECTED_FILE_NODE_NAME = "file";
  private static final ExpectedNodeValueManager INSTANCE = new ExpectedNodeValueManager();

  public static ExpectedNodeValueManager getInstance() {
    return INSTANCE;
  }

  @Override
  public void updateNodesValues(Node xmlRootNode) {
    ExpectedFileUtil.getNodesContainingExpectedFile(xmlRootNode).forEach(node -> {
      Node fileAttribute = XMLUtil.getNodeAttribute(node, EXPECTED_FILE_NODE_NAME, true);
      Node fileNode = XMLUtil.findNodeByName(EXPECTED_FILE_NODE_NAME, node, true);
      if (fileAttribute instanceof Attr) {
        updateNodeAttribute(fileAttribute);
      }
      else if (fileNode != null) {
        updateChildNodeValue(fileNode);
      }
    });
  }

  @Override
  protected String getNodeValue(int stepNumber) {
    return ExpectedFileUtil.getFormattedExpectedFileName(stepNumber);
  }
}
