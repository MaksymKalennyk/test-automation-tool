// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.ui;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd.DropLocationInfo;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTreeUI;
import javax.swing.tree.*;
import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Supplier;

/**
 * {@code CustomTreeUI} is a custom implementation of {@link BasicTreeUI} designed to override
 * the default rendering behavior of a Swing {@link JTree} to achieve a custom visual representation
 * for the XML Preview tree component used in the Testum UI editor.
 *
 * <p>Key features of this class:</p>
 * <ul>
 *   <li>Disables default selection background painting for a cleaner look.</li>
 *   <li>Draws custom vertical and horizontal connector lines between nodes.</li>
 *   <li>Overrides the drop indicator logic to display a smooth, solid green line during drag-and-drop operations.</li>
 * </ul>
 *
 * <p>Usage example:</p>
 * <pre>
 * JTree tree = new JTree();
 * tree.setUI(new CustomTreeUI());
 * </pre>
 */
public class CustomTreeUI extends BasicTreeUI {

  private final Supplier<DropLocationInfo> dropLocationInfoSupplier;
  private final Supplier<? extends DefaultMutableTreeNode> rootNodeSupplier;

  private static final  int LAST_COMPONENT_MARGIN = 16;

  public CustomTreeUI(Supplier<DropLocationInfo> dropLocationInfoSupplier,
                      Supplier<? extends DefaultMutableTreeNode> rootNodeSupplier) {
    this.dropLocationInfoSupplier = dropLocationInfoSupplier;
    this.rootNodeSupplier = rootNodeSupplier;
  }

  /**
   * Overrides the default behavior to add a custom mouse listener to
   * handle specific logic when the mouse is released outside the tree area:
   * if mouse is released outside the tree area, invalidate drop location.
   *
   * @param c the {@link JComponent} to install the UI on, expected to be an instance of {@link JTree}
   */
  @Override
  public void installUI(JComponent c) {
    super.installUI(c);
    JTree tree = (JTree) c;
    tree.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseReleased(MouseEvent e) {
        if(dropLocationInfoSupplier.get() != null) {
          dropLocationInfoSupplier.get().setPath(null);
        }
      }
    });
  }

  /**
   * Paints all tree rows and the custom connection lines.
   * Called automatically by the Swing rendering system.
   *
   * @param g the {@link Graphics} context in which to paint
   * @param c the component being painted (expected to be {@link JTree})
   */
  @Override
  public void paint(Graphics g, JComponent c) {
    super.paint(g, c);

    Graphics2D g2 = (Graphics2D)g.create();
    g2.setColor(UIConstant.Colors.INACTIVE_COLOR);
    g2.setStroke(new BasicStroke(
      1f,
      BasicStroke.CAP_BUTT,
      BasicStroke.JOIN_MITER,
      10f,
      new float[]{4f, 4f},
      0f
    ));

    DefaultMutableTreeNode rootNode = rootNodeSupplier.get();
    if (rootNode != null) {
      paintChildrenLines(g2, (JTree)c, new TreePath(rootNode));
    }

    g2.dispose();
  }

  /**
   * Recursively paints vertical and horizontal lines between parent and child nodes.
   *
   * @param g2         the {@link Graphics2D} object used to draw lines
   * @param tree       the {@link JTree} component
   * @param parentPath the path to the parent node
   */
  private void paintChildrenLines(Graphics2D g2, JTree tree, TreePath parentPath) {
    Object parent = parentPath.getLastPathComponent();
    TreeModel model = tree.getModel();
    int childCount = model.getChildCount(parent);

    for (int i = 0; i < childCount; i++) {
      Object child = model.getChild(parent, i);
      TreePath childPath = parentPath.pathByAddingChild(child);

      Rectangle parentBounds = tree.getPathBounds(parentPath);
      Rectangle childBounds = tree.getPathBounds(childPath);
      if (parentBounds == null || childBounds == null) continue;

      int x = parentBounds.x - 10;
      int y1 = parentBounds.y + parentBounds.height / 2;
      int y2 = childBounds.y + childBounds.height / 2;

      g2.drawLine(x, y1, x, y2);
      g2.drawLine(x, y2, childBounds.x, y2);

      paintChildrenLines(g2, tree, childPath);
    }
  }

  /**
   * Draws a green insertion line to indicate the drop location during drag-and-drop operations.
   *
   * <p>This method leverages {@link XmlPreviewTree#getDropLocationInfo()} to extract the intended
   * insertion point and renders a solid green line from the parent node to the drop target.</p>
   *
   * @param g the {@link Graphics} context used for painting
   */
  @Override
  protected void paintDropLine(Graphics g) {
    DropLocationInfo dropInfo = dropLocationInfoSupplier.get();

    if (dropInfo == null || dropInfo.getPath() == null) return;

    TreePath dropPath = dropInfo.getPath();
    int childIndex = dropInfo.getChildIndex();
    TreeModel model = tree.getModel(); // still valid here, 'tree' is from BasicTreeUI

    if (childIndex == -1) {
      TreePath parentPath = dropPath.getParentPath();
      if (parentPath != null) {
        DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) parentPath.getLastPathComponent();
        Tag<?> tag = null;
        Object userObject = parentNode.getUserObject();
        if (userObject instanceof Tag<?>) {
          tag = (Tag<?>) userObject;
        }
        if (tag != null && tag.getSubTagClasses() != null && !tag.getSubTagClasses().isEmpty()) {
          return;
        }
      }
    }

    Graphics2D g2 = (Graphics2D)g.create();
    g2.setColor(UIConstant.Colors.AVAILABLE_PLACE_TO_DROP_COLOR);
    g2.setStroke(new BasicStroke(
      2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0.5f,
      new float[]{6f, 6f}, 0f
    ));

    if (childIndex != -1) {
      Object parent = dropPath.getLastPathComponent();
      Object lastTreeComponent = tree.getPathForRow(tree.getRowCount() - 1).getLastPathComponent();

      if (isEmptyParent(model, parent, dropPath)) {
        paintDropLineAfterEmptyParent(g2, tree, dropPath, lastTreeComponent);
        return;
      }

      if (isInsertAfterLastChild(model, parent, childIndex)) {
        Rectangle lastVisibleBounds = findLastVisibleChildBounds(model, tree, dropPath, parent);
        if (lastVisibleBounds != null) {
          paintDropLineAfterBounds(g2, tree, dropPath, lastVisibleBounds);
          return;
        }
      }

      Rectangle nextChildBounds = findNextChildBounds(model, tree, dropPath, parent, childIndex);
      if (nextChildBounds != null) {
        paintDropLineBetweenBounds(g2, tree, dropPath, nextChildBounds);
      }
    } else {
      Rectangle parentBounds = tree.getPathBounds(dropPath.getParentPath());
      Rectangle targetBounds = tree.getPathBounds(dropPath);
      if (parentBounds != null && targetBounds != null) {
        paintDropLineBetweenBounds(g2, tree, dropPath.getParentPath(), targetBounds);
      }
    }
    g2.dispose();
  }

  private static void paintDropLineAfterEmptyParent(Graphics2D g2, JTree tree, TreePath dropPath, Object lastTreeComponent) {
    Rectangle parentBounds = tree.getPathBounds(dropPath);
    if (parentBounds == null) {
      return;
    }
    int lineX = parentBounds.x - 10;
    int startY = parentBounds.y + parentBounds.height / 2;
    int midY = parentBounds.y + parentBounds.height;
    if (lastTreeComponent.equals(dropPath.getLastPathComponent())) {
      midY += LAST_COMPONENT_MARGIN;
    }
    int endX = parentBounds.x + 20;

    g2.drawLine(lineX, startY, lineX, midY);
    g2.drawLine(lineX, midY, endX, midY);
    g2.fillOval(endX - 3, midY - 3, 6, 6);
    g2.dispose();
  }

  private static Rectangle findLastVisibleChildBounds(TreeModel model, JTree tree, TreePath dropPath, Object parent) {
    Rectangle lastVisibleBounds = tree.getPathBounds(dropPath);
    if (model.getChildCount(parent) > 0) {
      Object child = model.getChild(parent, model.getChildCount(parent) - 1);
      TreePath childPath = dropPath.pathByAddingChild(child);
      Rectangle childBounds = tree.getPathBounds(childPath);

      while (childBounds != null && model.getChildCount(child) > 0) {
        child = model.getChild(child, model.getChildCount(child) - 1);
        childPath = childPath.pathByAddingChild(child);
        Rectangle nextChildBounds = tree.getPathBounds(childPath);
        if (nextChildBounds == null) break;
        childBounds = nextChildBounds;
      }
      if (childBounds != null) {
        lastVisibleBounds = childBounds;
      }
    }
    return lastVisibleBounds;
  }

  private static void paintDropLineAfterBounds(Graphics2D g2, JTree tree, TreePath dropPath, Rectangle bounds) {
    Rectangle parentBounds = tree.getPathBounds(dropPath);
    if (parentBounds == null) {
      return;
    }
    int lineX = parentBounds.x - 10;
    int startY = parentBounds.y + parentBounds.height / 2;
    int endY = bounds.y + bounds.height + 7;
    int x = parentBounds.x + 20;

    g2.drawLine(lineX, startY, lineX, endY);
    g2.drawLine(lineX, endY, x, endY);
    g2.fillOval(x - 3, endY - 3, 6, 6);
    g2.dispose();
  }

  private static Rectangle findNextChildBounds(TreeModel model, JTree tree, TreePath dropPath, Object parent, int childIndex) {
    Object nextChild = model.getChild(parent, childIndex);
    return tree.getPathBounds(dropPath.pathByAddingChild(nextChild));
  }

  private static void paintDropLineBetweenBounds(Graphics2D g2, JTree tree, TreePath parentPath, Rectangle targetBounds) {
    Rectangle parentBounds = tree.getPathBounds(parentPath);
    if (parentBounds == null || targetBounds == null){
      return;
    }

    int lineX = parentBounds.x - 10;
    int startY = parentBounds.y + parentBounds.height / 2;
    int endY = targetBounds.y;

    if (startY >= endY) {
      endY = parentBounds.y + parentBounds.height + LAST_COMPONENT_MARGIN;
    }

    int horizontalOffset = Math.max(20, targetBounds.x + 10 - lineX);

    g2.drawLine(lineX, startY, lineX, endY);
    g2.drawLine(lineX, endY, lineX + horizontalOffset, endY);
    g2.fillOval(lineX + horizontalOffset - 3, endY - 3, 6, 6);
    g2.dispose();
  }

  private static boolean isInsertAfterLastChild(TreeModel model, Object parent, int childIndex) {
    return childIndex >= model.getChildCount(parent);
  }

  private boolean isEmptyParent(TreeModel model, Object parent, TreePath dropPath) {
    return model.getChildCount(parent) == 0 && tree.getPathBounds(dropPath) != null;
  }

}
