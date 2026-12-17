// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.BeforeNodeRemovedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeRemovedEvent;
import org.w3c.dom.Element;

import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.event.MouseEvent;

/**
 * Handles the "Delete" interaction within the XML Preview Tree.
 * <p>This action validates if a node is deletable based on its underlying {@link Tag}
 * and orchestrates the removal process by firing appropriate lifecycle events
 * before and after the node is detached from the UI and the DOM.</p>
 *
 * @author Bohdan Shakhov
 */
public final class DeleteNodeClickAction implements ScenarioTreeClickAction {

  private final XmlPreviewTree scenarioUITree;

  /**
   * The size (in pixels) of the square hit-box area located at the top-right corner of the node.
   */
  private static final int DELETE_BUTTON_SIZE = 20;

  public DeleteNodeClickAction(final XmlPreviewTree scenarioUITree) {
    this.scenarioUITree = scenarioUITree;
  }

  @Override
  public boolean isHit(final MouseEvent event, final Rectangle bounds, final DefaultMutableTreeNode clickedNode) {
    return isClickInsideDeleteButtonArea(event.getX(), event.getY(), bounds);
  }

  /**
   * Validates the node's deletability and executes the removal logic.
   * <p>The node is only removed if its associated {@link Tag} class is marked as deletable
   * via {@link TagUtils#isDeletableBaseClassForTag}.</p>
   *
   * @param clickedNode    the node to be potentially removed.
   * @param fileEditor     the active editor context for DOM node lookups.
   */
  @Override
  public void execute(final DefaultMutableTreeNode clickedNode, final XmlPreviewFileEditor fileEditor) {
    Tag<?> currentTag = (Tag<?>)clickedNode.getUserObject();
    if (TagUtils.isDeletableBaseClassForTag(currentTag.getClazz())) {
      removeNode(clickedNode, fileEditor);
    }
  }

  @Override
  public void execute(final MouseEvent e, final DefaultMutableTreeNode clickedNode, final XmlPreviewFileEditor fileEditor) {
    this.execute(clickedNode, fileEditor);
  }

  /**
   * Internal logic to check if coordinates fall within the top-right square of the node.
   */
  private static boolean isClickInsideDeleteButtonArea(final int clickX, final int clickY, final Rectangle bounds) {
    int nodeRightX = bounds.x + bounds.width;
    int nodeTopY = bounds.y;

    return clickX >= (nodeRightX - DELETE_BUTTON_SIZE) && clickY <= (nodeTopY + DELETE_BUTTON_SIZE);
  }

  /**
   * Performs the multistep removal of a node:
   * <ol>
   * <li>Retrieves the corresponding XML {@link Element}.</li>
   * <li>Fires a {@link BeforeNodeRemovedEvent}.</li>
   * <li>Removes the node from the tree model.</li>
   * <li>Fires a {@link NodeRemovedEvent} to sync with the underlying document.</li>
   * </ol>
   */
  private void removeNode(final DefaultMutableTreeNode clickedNode, final XmlPreviewFileEditor fileEditor) {
    Element nodeToRemove = fileEditor.getXmlNodeByUiNode(clickedNode);
    this.scenarioUITree.fireEvent(new BeforeNodeRemovedEvent(clickedNode, nodeToRemove));
    this.scenarioUITree.removeNodeFromParent(clickedNode);
    this.scenarioUITree.fireEvent(new NodeRemovedEvent(clickedNode, nodeToRemove));
  }
}
