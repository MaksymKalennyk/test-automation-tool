// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.AttributesPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeDoubleClickedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeRemovedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeSelectedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.util.TreeUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.XmlParsingErrorPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.toolWindow.EmbeddedToolWindow;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.tree.TreeUtil;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.Enumeration;
import java.util.Set;

public final class TreeViewService {

  private final TestlumLogger LOG = TestlumLogger.of(TreeViewService.class);
  private final SplitterService splitterService;
  private final EmbeddedToolWindow attributesToolWindow;
  private final AttributesPanel attributesPanel;
  private final UiNodeMapping mapping;
  private final XmlPreviewFileEditor editor;

  private XmlPreviewTree xmlTree;
  private Document lastRenderedDom;

  public TreeViewService(final XmlPreviewFileEditor editor,
                         final SplitterService splitterService,
                         final EmbeddedToolWindow attributesToolWindow,
                         final AttributesPanel attributesPanel,
                         final UiNodeMapping mapping) {
    this.editor = editor;
    this.splitterService = splitterService;
    this.attributesToolWindow = attributesToolWindow;
    this.attributesPanel = attributesPanel;
    this.mapping = mapping;
  }

  public @Nullable XmlPreviewTree getXmlTree() {
    return xmlTree;
  }

  public void updateTreePanel(@Nullable Document dom, boolean isValid, @Nullable String errorMessage) {
    LOG.debug()
      .with("filePath", editor.getFile().getPath())
      .log("Updating tree panel");
    if (isValid && dom != null && dom == lastRenderedDom && xmlTree != null) {
      LOG.debug().log("Skipping tree update, because dom is the same");
      return;
    }
    XmlPreviewTree oldXmlTree = xmlTree;
    JPanel panel = new JPanel(new BorderLayout());

    if (isValid && dom != null) {
      mapping.clear();
      xmlTree = new XmlPreviewTree(editor);
      attributesPanel.invalidate();
      NodeNumerator.numerateNodes(dom.getDocumentElement(), editor);
      expandAllNodesAndUpdateUI(xmlTree);

      xmlTree.addXmlPreviewTreeListener(NodeSelectedEvent.class, e -> {
        attributesPanel.clearFocusHistory();
        attributesPanel.addNodeRenderer(e.getSelectedNode());
      });
      xmlTree.addXmlPreviewTreeListener(NodeDoubleClickedEvent.class, e -> {
        ApplicationManager.getApplication().invokeLater(attributesToolWindow::openToolWindow);
      });
      xmlTree.addXmlPreviewTreeListener(NodeRemovedEvent.class, e -> {
        disposeAttributesPanel(e.getUiNode());
      });

      panel.add(new JBScrollPane(xmlTree), BorderLayout.CENTER);

      if (oldXmlTree != null) {
        if (oldXmlTree.getLastSelectedPathComponent() != null) {
          TreeUtils.copySelectionByIndex(oldXmlTree, xmlTree);
        }
        if (xmlTree.getLastSelectedPathComponent() != null) {
          attributesPanel.addNodeRenderer(((DefaultMutableTreeNode) xmlTree.getLastSelectedPathComponent()));
        } else {
          attributesPanel.disposeAttributesContent(((DefaultMutableTreeNode) oldXmlTree.getLastSelectedPathComponent()));
        }
        xmlTree.scrollRectToVisible(oldXmlTree.getVisibleRect());
      }
      xmlTree.requestFocusInWindow();
      lastRenderedDom = dom;
    } else {
      XmlParsingErrorPanel errorPanel = new XmlParsingErrorPanel(errorMessage);
      panel.add(errorPanel, BorderLayout.CENTER);
      lastRenderedDom = null;
      LOG.debug().log("Skipping tree update, because dom is null or invalid");
    }

    splitterService.setInnerComponent(panel);
    setComponentResizeListener(panel);
  }

  private void setComponentResizeListener(final JPanel panel) {
    panel.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        if (xmlTree != null) {
          int rowHeight = xmlTree.getRowHeight();
          xmlTree.setRowHeight(1);
          xmlTree.setRowHeight(rowHeight);
        }
      }
    });
  }

  public void disposeAttributesPanel(DefaultMutableTreeNode node) {
    attributesPanel.disposeAttributesContent(node);
    attributesToolWindow.setInitialState();
  }

  private void expandAllNodesAndUpdateUI(final XmlPreviewTree tree) {
    TreeModel model = tree.getModel();
    if (model != null && model.getRoot() != null) {
      if (!SwingUtilities.isEventDispatchThread()) {
        SwingUtilities.invokeLater(() -> {
          Timer updateTimer = new Timer(UpdateScheduler.UPDATE_UI_TIMER_TIMEOUT, e -> {
            SwingUtilities.invokeLater(() -> {
              if (tree.getExpandedNodeIds().isEmpty()) {
                TreeUtil.expandAll(tree);
              } else {
                restoreExpandedPaths(tree);
              }
              splitterService.restoreToolWindowsState();
            });
          });
          updateTimer.setRepeats(false);
          updateTimer.start();
        });
      } else {
        if (tree.getExpandedNodeIds().isEmpty()) {
          TreeUtil.expandAll(tree);
        } else {
          restoreExpandedPaths(tree);
        }
        SwingUtilities.invokeLater(splitterService::restoreToolWindowsState);
      }
    }
  }

  private void restoreExpandedPaths(final XmlPreviewTree tree) {
    Set<String> expandedNodeIds = tree.getExpandedNodeIds();
    DefaultMutableTreeNode rootNode = (DefaultMutableTreeNode) tree.getModel().getRoot();

    for (String nodeId : expandedNodeIds) {
      TreePath path = findNodePathById(rootNode, nodeId);
      if (path != null) {
        tree.expandPath(path);
      }
    }
  }

  private TreePath findNodePathById(final DefaultMutableTreeNode rootNode, final String nodeId) {
    Enumeration<TreeNode> nodes = rootNode.depthFirstEnumeration();
    while (nodes.hasMoreElements()) {
      DefaultMutableTreeNode node = (DefaultMutableTreeNode) nodes.nextElement();
      String currentNodeId = TagUtils.getParentHierarchyWithIndices(node);
      if (nodeId == null || nodeId.equals(currentNodeId)) {
        return new TreePath(node.getPath());
      }
    }
    return null;
  }
}
