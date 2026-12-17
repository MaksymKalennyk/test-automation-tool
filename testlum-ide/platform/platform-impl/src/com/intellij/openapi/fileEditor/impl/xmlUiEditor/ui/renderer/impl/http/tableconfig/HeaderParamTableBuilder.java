// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.List;
import java.util.Optional;

public class HeaderParamTableBuilder implements ConditionalTableParamBuilder{

  private static final String QUERY_PARAM_NODE = "queryParam";

  private static final String BODY_NODE = "body";

  private boolean isAlreadyInserted;

  @Override
  public boolean shouldHandle(boolean isHeader, boolean isQueryParam) {
    return isHeader;
  }

  @Override
  public void handleInsertion(Node elementToBeInserted, Node parentNode, List<Node> tableParams, Node foundParent) {
    handleHeaderInsertion(parentNode, tableParams, (Element)elementToBeInserted, foundParent);
    tableParams.add(elementToBeInserted);
  }

  /**
   * A method that handles header insertion logic in following cases:
   * - inserting when there is a queryParam before if
   * - inserting header as usually if there is no queryParam
   * - inserting before body if there is headers or queryParam nodes
   */
  private void handleHeaderInsertion(Node parentNode, List<Node> tableParams, Element dataNode, Node foundParent) {
    List<Node> queryParamNodes = XMLUtil.findNodesByName(QUERY_PARAM_NODE, foundParent, false);
    Optional<Node> firstQueryParamNode = queryParamNodes.stream().findFirst();
    if (firstQueryParamNode.isPresent()) {
      XMLUtil.insertToParent(dataNode, (Element) foundParent, 1);
      return;
    }
    if (!tableParams.isEmpty()) {
      Node lastInsertedNode = tableParams.get(tableParams.size() - 1);
      List<Element> elements = XMLUtil.getChildElements(parentNode);
      Node lastChildElement = elements.get(elements.size() - 1);
      if (lastChildElement != lastInsertedNode) {
        foundParent.insertBefore(dataNode, lastChildElement);
      } else {
        foundParent.appendChild(dataNode);
      }
    } else {
      insertHeaderBeforeBody(parentNode, dataNode, foundParent);
    }
  }

  private void insertHeaderBeforeBody(Node parentNode, Element dataNode, Node parent) {
    Node bodyNode = XMLUtil.findNodeByName(BODY_NODE, parentNode, false);
    if (bodyNode != null) {
      parent.insertBefore(dataNode, bodyNode);
    }
    else {
      parent.appendChild(dataNode);
    }
  }
}
