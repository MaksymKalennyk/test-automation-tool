// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Node;

import java.util.List;

public class QueryParamTableBuilder implements ConditionalTableParamBuilder {

  @Override
  public boolean shouldHandle(boolean isHeader, boolean isQueryParam) {
    return isQueryParam;
  }

  @Override
  public void handleInsertion(Node elementToBeInserted, Node parentNode, List<Node> tableParams, Node parent) {
    handleQueryParamInsertion(elementToBeInserted, parentNode);
    tableParams.add(elementToBeInserted);
  }

  /**
   * A method that inserts query parameter {@link Node} after last header {@link Node} or just appends if empty headers
   *
   * @param parentNode a provided {@link Node}
   * @param dataNode   {@link Node} that needs to be inserted
   */
  private void handleQueryParamInsertion(Node dataNode, Node parentNode) {
    List<Node> existingHeaders = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.header"), parentNode, false);
    Node lastHeader = existingHeaders.isEmpty() ? XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.response"), parentNode, false)
                                                : existingHeaders.get(existingHeaders.size() - 1);
    XMLUtil.insertAfter(parentNode, lastHeader, dataNode);
  }
}
