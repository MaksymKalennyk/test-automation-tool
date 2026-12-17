// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.StepState;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.XmlTreeNodeSuccessStateHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.testlum.impl.TestlumIdeBundle;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.util.Map;

public class TagNodeHelper {

  public static int calculateNodeWidth(DefaultMutableTreeNode uiTreeNode, int treePanelWidth) {
    double ratio = UIConstant.XML_NODE_WIDTH_RATIO;
    int margin = UIConstant.MARGIN_OF_NODE_LEVEL_IN_TREE;
    return (int) (treePanelWidth * ratio - ((uiTreeNode.getLevel() - 1) * margin));
  }

  public static JPanel createMainRectangle(JPanel nodeComponent, SpringLayout layout) {
    JPanel rectangle = new JPanel();
    rectangle.setOpaque(false);
    nodeComponent.add(rectangle);

    layout.putConstraint(SpringLayout.NORTH, rectangle, 10, SpringLayout.NORTH, nodeComponent);
    layout.putConstraint(SpringLayout.WEST, rectangle, 0, SpringLayout.WEST, nodeComponent);
    layout.putConstraint(SpringLayout.SOUTH, rectangle, -8, SpringLayout.SOUTH, nodeComponent);
    layout.putConstraint(SpringLayout.EAST, rectangle, 0, SpringLayout.EAST, nodeComponent);

    return rectangle;
  }

  public static JPanel createRightPanel(int componentHeight, JPanel nodeComponent,
                                  SpringLayout layout, JPanel mainRectangle) {
    JPanel right = new JPanel(new SpringLayout());
    right.setPreferredSize(new Dimension(35, componentHeight));
    right.setOpaque(false);
    nodeComponent.add(right);

    layout.putConstraint(SpringLayout.NORTH, right, 0, SpringLayout.NORTH, mainRectangle);
    layout.putConstraint(SpringLayout.SOUTH, right, 0, SpringLayout.SOUTH, mainRectangle);
    layout.putConstraint(SpringLayout.EAST, right, 0, SpringLayout.EAST, mainRectangle);

    return right;
  }

  public static JLabel addErrorIcon(JPanel nodeComponent, SpringLayout layout,
                              JPanel mainRectangle, JPanel rightPanel) {
    JLabel errorIcon = new JLabel(AllIcons.Actions.Error);
    nodeComponent.add(errorIcon);
    errorIcon.setVisible(false);

    layout.putConstraint(SpringLayout.NORTH, errorIcon, 0, SpringLayout.NORTH, mainRectangle);
    layout.putConstraint(SpringLayout.SOUTH, errorIcon, 0, SpringLayout.SOUTH, mainRectangle);
    layout.putConstraint(SpringLayout.EAST, errorIcon, 0, SpringLayout.WEST, rightPanel);

    return errorIcon;
  }

  public static void addDeleteButton(JPanel nodeComponent, SpringLayout layout) {
    JLabel deleteButton = new JLabel(AllIcons.Actions.Trash2);
    deleteButton.setOpaque(false);
    nodeComponent.add(deleteButton);

    layout.putConstraint(SpringLayout.NORTH, deleteButton, 0, SpringLayout.NORTH, nodeComponent);
    layout.putConstraint(SpringLayout.EAST, deleteButton, 0, SpringLayout.EAST, nodeComponent);
  }

  public static void updateErrorState(Element xmlNode,
                                JPanel nodeComponent, JLabel errorIcon) {
    boolean isNodeValid = ScenarioXmlValidator.getInstance().isNodeValid(xmlNode);
    Map<Node, String> errorMessageMap = ScenarioXmlValidator.getInstance().getErrorMessageMap();
    if (!isNodeValid) {
      nodeComponent.setToolTipText(errorMessageMap.getOrDefault(xmlNode, TestlumIdeBundle.message("node.error.children")));
      errorIcon.setVisible(true);
    } else {
      errorIcon.setVisible(false);
    }
  }

  public static int calculateTotalDrift(final Node targetNode, final String scenarioPath) {
    Map<Integer, StepState> stateMap =
      XmlTreeNodeSuccessStateHolder.getSuccessfulStepNumbersState().get(scenarioPath);
    if (stateMap == null || stateMap.isEmpty()) {
      return 0;
    }
    Node root = getParentNode(targetNode);
    NodeDriftContext driftContext = new NodeDriftContext();
    calculateNodeDrift(root, targetNode, stateMap, driftContext);
    return driftContext.drift;
  }

  private static Node getParentNode(Node targetNode) {
    Node root = targetNode;
    while (root.getParentNode() != null && root.getParentNode().getNodeType() == Node.ELEMENT_NODE) {
      root = root.getParentNode();
    }
    return root;
  }

  private static void calculateNodeDrift(final Node processedNode, final Node target,
                                         final Map<Integer, StepState> stateMap, final NodeDriftContext driftContext) {
    if (driftContext.foundTarget || processedNode == null) {
      return;
    }
    if (processedNode == target) {
      driftContext.foundTarget = true;
      return;
    }
    if (processedNode.getNodeType() == Node.ELEMENT_NODE) {
      NodeNumerator.NodeNumberMetadata meta = NodeNumerator.getNodeNumberMetadata(processedNode);
      boolean nodeFailedOrSkipped = false;
      if (meta != null) {
        int totalShift = meta.stepNumber() - driftContext.drift;
        StepState state = stateMap.get(totalShift);
        if (StepState.SKIPPED.equals(state)) {
          nodeFailedOrSkipped = true;
        }
      }
      calculateDriftForChildren(processedNode, target, nodeFailedOrSkipped, stateMap, driftContext);
    }
  }

  private static void calculateDriftForChildren(final Node processedNode, final Node target, final boolean nodeFailedOrSkipped,
                                                final Map<Integer, StepState> stateMap, final NodeDriftContext driftContext) {
    NodeList children = processedNode.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (driftContext.foundTarget) {
        return;
      }
      if (nodeFailedOrSkipped) {
        addChildrenStepsToDrift(child, target, driftContext);
      } else {
        calculateNodeDrift(child, target, stateMap, driftContext);
      }
    }
  }

  private static void addChildrenStepsToDrift(final Node childNode, final Node target, final NodeDriftContext driftContext) {
    if (driftContext.foundTarget || childNode == null) {
      return;
    }
    if (childNode == target) {
      driftContext.foundTarget = true;
      return;
    }
    if (childNode.getNodeType() == Node.ELEMENT_NODE) {
      if (NodeNumerator.getNodeNumberMetadata(childNode) != null) {
        driftContext.drift++;
      }
      NodeList children = childNode.getChildNodes();
      for (int i = 0; i < children.getLength(); i++) {
        addChildrenStepsToDrift(children.item(i), target, driftContext);
      }
    }
  }

  private static class NodeDriftContext {
    int drift = 0;
    boolean foundTarget = false;
  }

}
