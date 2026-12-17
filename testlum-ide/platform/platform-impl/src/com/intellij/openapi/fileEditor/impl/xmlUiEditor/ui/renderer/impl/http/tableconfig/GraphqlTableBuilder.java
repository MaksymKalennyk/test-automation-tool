// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.Node;

import java.util.List;

import static com.intellij.testlum.impl.TestlumNodeNamesBundle.message;

public class GraphqlTableBuilder {

  void handleInsertion(Node nodeToInsert, List<Node> tableParams, Node parent, Node foundParent) {
    handleHeaderInsertion(parent, nodeToInsert);
    tableParams.add(nodeToInsert);
  }

  private void handleHeaderInsertion(Node parentNode, Node nodeToInsert) {
    if (message("node.response").equals(parentNode.getNodeName())) {
      parentNode.appendChild(nodeToInsert);
      return;
    }

    List<String> afterHeader = List.of(message("node.body"), message("node.param"));
    for (String tag : afterHeader) {
      Node nextTag = XMLUtil.findNodeByName(tag, parentNode, false);
      if (nextTag != null) {
        parentNode.insertBefore(nodeToInsert, nextTag);
        return;
      }
    }
    parentNode.appendChild(nodeToInsert);
  }

}
