// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.StepState;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.XmlTreeNodeSuccessStateHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.awt.*;
import java.util.Map;
import java.util.Set;

public final class NodeColoringHandler {

  private static final Set<String> NEVER_COLORED_NODE_NAMES = Set.of(
    TestlumNodeNamesBundle.message("node.overview"),
    TestlumNodeNamesBundle.message("node.settings")
  );

  /**
   * Determines the background color for the given XML node based on its step success state
   * and its relationship to its parent and child nodes in the hierarchy.
   *
   * The color is resolved considering the following:
   * - If the node should never be colored, it returns null.
   * - First, it computes the color for the node itself, then the "worst" color among
   *   its descendants, and combines them to determine the node's color based on priority.
   * - If the node doesn't contribute a specific color, it evaluates the parent node's color,
   *   with certain rules about specific node types.
   */
  public Color getBackgroundColorBasedOnStepSuccessState(final Node xmlNode, final String scenarioPath) {
    if (xmlNode == null) {
      return null;
    }
    if (shouldNotBeColored(xmlNode)) {
      return null;
    }
    Color ownColor = resolveNodeOwnColor(xmlNode, scenarioPath);
    Color colorFromChildren = worstDescendantColor(xmlNode, scenarioPath);
    Color nodeColor = worst(ownColor, colorFromChildren);
    if (nodeColor != null) {
      return nodeColor;
    }
    Node parent = xmlNode.getParentNode();
    if (parent != null && parent.getNodeType() == Node.ELEMENT_NODE) {
      Color parentColor = getBackgroundColorBasedOnStepSuccessState(parent, scenarioPath);
      if (parentColor != null && (TestlumNodeNamesBundle.message("node.image").equals(parent.getNodeName()) ||
                                  TestlumNodeNamesBundle.message("node.wait").equals(parent.getNodeName()))) {
        return parentColor;
      }
      if (UIConstant.Colors.FAILURE.equals(parentColor) || UIConstant.Colors.SKIPPED.equals(parentColor)) {
        return UIConstant.Colors.SKIPPED;
      }
    }
    return null;
  }

  /**
   * Determines if the specified node is never intended to be colored.
   */
  private boolean shouldNotBeColored(Node node) {
    return NEVER_COLORED_NODE_NAMES.contains(node.getNodeName());
  }

  /**
   * Resolves the color associated with the specified node based on its step execution state.
   */
  private Color resolveNodeOwnColor(Node node, String scenarioPath) {
    if (NodeNumerator.getNodeIgnoreData(node) != null) {
      return null;
    }
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.getNodeNumberMetadata(node);
    if (metadata == null) {
      return null;
    }
    Map<Integer, StepState> map = XmlTreeNodeSuccessStateHolder.getSuccessfulStepNumbersState().get(scenarioPath);
    if (map == null) {
      return null;
    }
    int correctedKey = metadata.stepNumber() - TagNodeHelper.calculateTotalDrift(node, scenarioPath);
    if (!map.containsKey(correctedKey)) {
      return null;
    }
    StepState state = map.get(correctedKey);
    if (state == StepState.FAILURE) {
      return UIConstant.Colors.FAILURE;
    }
    if (state == StepState.SKIPPED) {
      return UIConstant.Colors.SKIPPED;
    }
    return UIConstant.Colors.SUCCESS;
  }

  /**
   * Determines the "worst" color among a node's descendants based on the priority order.
   */
  private Color worstDescendantColor(Node node, String scenarioPath) {
    Color worstColor = null;
    NodeList children = node.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (child.getNodeType() != Node.ELEMENT_NODE) {
        continue;
      }
      Color childOwnColor = resolveNodeOwnColor(child, scenarioPath);
      Color childChidrenColor = worstDescendantColor(child, scenarioPath);
      Color childColor = worst(childOwnColor, childChidrenColor);
      worstColor = worst(worstColor, childColor);
      if (UIConstant.Colors.FAILURE.equals(worstColor)) {
        return worstColor;
      }
    }
    return worstColor;
  }

  /**
   * Determines the "worst" color between two input colors.
   * The priority order is FAILURE, then SKIPPED, then SUCCESS.
   */
  private static Color worst(Color a, Color b) {
    if (UIConstant.Colors.FAILURE.equals(a) || UIConstant.Colors.FAILURE.equals(b)) {
      return UIConstant.Colors.FAILURE;
    }
    if (UIConstant.Colors.SKIPPED.equals(a) || UIConstant.Colors.SKIPPED.equals(b)) {
      return UIConstant.Colors.SKIPPED;
    }
    if (UIConstant.Colors.SUCCESS.equals(a) || UIConstant.Colors.SUCCESS.equals(b)) {
      return UIConstant.Colors.SUCCESS;
    }
    return null;
  }

}
