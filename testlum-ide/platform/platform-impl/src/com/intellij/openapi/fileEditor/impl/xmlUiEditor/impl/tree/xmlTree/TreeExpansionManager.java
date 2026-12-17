// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

public class TreeExpansionManager {

  public static Set<String> trackExpandedStates(JTree tree, DefaultMutableTreeNode transNode) {
    Set<String> expandedState = new HashSet<>();
    trackExpandedStatesRecursive(tree, transNode, transNode, expandedState);
    return expandedState;
  }

  public static void trackExpandedStatesRecursive(JTree jTree, DefaultMutableTreeNode parentNode, DefaultMutableTreeNode node, Set<String> expandedState) {
    TreePath path = new TreePath(node.getPath());
    boolean isExpanded = jTree.isExpanded(path);
    if (isExpanded) {
      expandedState.add(TagUtils.getParentHierarchyWithIndices(node, (DefaultMutableTreeNode)parentNode.getParent()));
    }

    Enumeration<TreeNode> children = node.children();
    while (children.hasMoreElements()) {
      DefaultMutableTreeNode child = (DefaultMutableTreeNode) children.nextElement();
      trackExpandedStatesRecursive(jTree, parentNode, child, expandedState);
    }
  }

  public static void expandTree(XmlPreviewTree tree, DefaultMutableTreeNode parentNode, DefaultMutableTreeNode newUiNode, Set<String> expandedStateSet) {
    TreePath path = new TreePath(newUiNode.getPath());
    String newUiNodeIdx = TagUtils.getParentHierarchyWithIndices(newUiNode, (DefaultMutableTreeNode)parentNode.getParent());
    if (expandedStateSet.contains(newUiNodeIdx)){
      tree.expandPath(path);
    }

    Enumeration<TreeNode> children = newUiNode.children();
    while (children.hasMoreElements()) {
      DefaultMutableTreeNode child = (DefaultMutableTreeNode) children.nextElement();
      expandTree(tree, parentNode, child, expandedStateSet);
    }
  }
}
