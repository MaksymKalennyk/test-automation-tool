// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.List;
import java.util.Optional;

import static com.intellij.testlum.impl.TestlumNodeNamesBundle.message;

public class ElasticTableBuilder {

  void handleInsertion(Node nodeToInsert, boolean isHeader, boolean isParam, List<Node> tableParams, Node parent, Node foundParent) {
    if (isHeader) {
      handleHeaderInsertion(parent, nodeToInsert);
    }
    else if (isParam) {
      handleParamInsertion(parent, nodeToInsert);
    }
    tableParams.add(nodeToInsert);
  }

  private void handleParamInsertion(Node parentNode, Node nodeToInsert) {
    List<Node> existingHeaders = XMLUtil.findNodesByName(message("node.header"), parentNode, false);
    Node lastHeader = existingHeaders.isEmpty() ? parentNode : existingHeaders.get(existingHeaders.size() - 1);
    XMLUtil.insertAfter(parentNode, lastHeader, nodeToInsert);
  }

  private void handleHeaderInsertion(Node parentNode, Node nodeToInsert) {
    List<String> orderedTags;
    if ("response".equals(parentNode.getNodeName())) {
      orderedTags = List.of(message("node.header"), message("node.warning"));
    } else {
      orderedTags = List.of(message("node.header"), message("node.param"),
                message("node.response"), message("node.body"));
    }

    for (String tag : orderedTags) {
      if (tag.equals(message("node.header"))) {
        continue;
      }

      Node nextTag = XMLUtil.findNodeByName(tag, parentNode, false);
      if (nextTag != null) {
        parentNode.insertBefore(nodeToInsert, nextTag);
        return;
      }
    }
    parentNode.appendChild(nodeToInsert);
  }
}
