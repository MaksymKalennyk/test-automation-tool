// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.ui.MessageType;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.ui.awt.RelativePoint;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class TreeUtils {

  public static void copySelectionByIndex(JTree sourceTree, JTree targetTree) {
    TreePath[] selectedPaths = sourceTree.getSelectionPaths();
    if (selectedPaths == null) {
      return;
    }

    List<TreePath> targetPaths = new ArrayList<>();
    for (TreePath sourcePath : selectedPaths) {
      TreePath targetPath = mapPathByIndex(sourcePath, sourceTree, targetTree);
      if (targetPath != null) {
        targetPaths.add(targetPath);
      }
    }

    targetTree.setSelectionPaths(targetPaths.toArray(new TreePath[0]));
  }

  private static TreePath mapPathByIndex(TreePath sourcePath, JTree sourceTree, JTree targetTree) {
    Object[] sourceNodes = sourcePath.getPath();

    TreeModel sourceModel = sourceTree.getModel();
    TreeModel targetModel = targetTree.getModel();

    Object targetNode = targetModel.getRoot();
    List<Object> targetPathList = new ArrayList<>();
    targetPathList.add(targetNode);

    Object currentSourceNode = sourceModel.getRoot();

    for (int i = 1; i < sourceNodes.length; i++) {
      int index = sourceModel.getIndexOfChild(currentSourceNode, sourceNodes[i]);
      if (index == -1 || targetModel.getChildCount(targetNode) <= index) {
        return null;
      }

      targetNode = targetModel.getChild(targetNode, index);
      targetPathList.add(targetNode);
      currentSourceNode = sourceNodes[i];
    }

    return new TreePath(targetPathList.toArray());
  }

  public static String getXmlTagNameFromPath(TreePath path) {
    Tag<?> tag = (Tag<?>)((DefaultMutableTreeNode)path.getLastPathComponent()).getUserObject();
    return tag.getXmlTagName();
  }

  /**
   * Method used to find XML node from TreePath based on its ancestors and index.
   */
  public static Node findXmlNodeByPath(TreePath path, Document document) {
    String xmlTagName = getXmlTagNameFromPath(path);
    return ContainerUtil.find(XMLUtil.findNodesByName(xmlTagName, document.getDocumentElement(), true),
                        node -> checkParentCompatibility(path, node));
  }

  /**
   * Method that recursively checks whether name and order index for XML node and TreePath are matching.
   */
  private static boolean checkParentCompatibility(TreePath path, Node node) {
    if (node == null) {
      return false;
    }
    String xmlTagName = getXmlTagNameFromPath(path);
    if (xmlTagName == null && "scenario".equals(node.getNodeName())) {
      return true;
    } else if (node.getNodeName().equals(xmlTagName) && getNodeIndex(node) == getPathIndex(path)) {
      return checkParentCompatibility(path.getParentPath(), node.getParentNode());
    }
    return false;
  }

  private static int getNodeIndex(Node node) {
    NodeList siblings = node.getParentNode().getChildNodes();
    int childIndex = -1;
    for (int i = 0; i < siblings.getLength(); i++) {
      Node child = siblings.item(i);
      if (child == node) {
        return childIndex + 1;
      } else if (child.getNodeType() == Node.ELEMENT_NODE) {
        childIndex++;
      }
    }
    return childIndex;
  }

  private static int getPathIndex(TreePath path) {
    DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode) path.getLastPathComponent();
    TreeNode parent = treeNode.getParent();
    if (parent != null) {
      return parent.getIndex(treeNode);
    }
    return -1;
  }

  public static void showWarningPopupOnXmlTree(final XmlPreviewTree tree, final Point point, final String message) {
    Balloon balloon = JBPopupFactory.getInstance()
      .createHtmlTextBalloonBuilder(message, MessageType.WARNING, null)
      .setFadeoutTime(1500)
      .createBalloon();
    RelativePoint relativePoint = new RelativePoint(tree, point);
    balloon.show(relativePoint, Balloon.Position.below);
  }
}
