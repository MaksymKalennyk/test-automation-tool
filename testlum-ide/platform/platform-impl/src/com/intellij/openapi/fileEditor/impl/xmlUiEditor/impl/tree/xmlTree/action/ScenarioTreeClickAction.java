package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;

import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.Optional;

/**
 * Represents a strategy for handling specific mouse click interactions within a tree node.
 * <p>Implementations define a "hit-box" area (like a button or icon) within the node's bounds.
 * When a user clicks the tree, the registry iterates through these actions to determine 
 * if a specific UI element was targeted.</p>
 *
 * @author Bohdan Shakhov
 * @see com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree
 */
public interface ScenarioTreeClickAction {

  /**
   * Determines whether the mouse event occurred within the interactive area of this action.
   *
   * @param event  the {@link MouseEvent} containing the click coordinates relative to the tree.
   * @param bounds the {@link Rectangle} representing the total display area of the clicked clickedNode.
   * @param clickedNode   the {@link DefaultMutableTreeNode} being interacted with.
   * @return {@code true} if the click coordinates fall within this action's specific hit-box; 
   * {@code false} otherwise.
   */
  boolean isHit(MouseEvent event, Rectangle bounds, DefaultMutableTreeNode clickedNode);

  /**
   * Executes the logic associated with this action.
   * * <p>This is typically called only if {@link #isHit} returns true. Examples include 
   * triggering a scenario run via {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.actions.ScenariosWithScopeRunning}
   * or opening an image preview editor.</p>
   *
   * @param clickedNode the {@link DefaultMutableTreeNode} on which the action should be performed.
   * @param fileEditor the {@link XmlPreviewFileEditor} of scenario UI builder which is used.
   */
  default void execute(DefaultMutableTreeNode clickedNode, XmlPreviewFileEditor fileEditor) {

  }

  /**
   * Executes the logic associated with this action.
   * * <p>This is typically called only if {@link #isHit} returns true. Examples include
   * triggering a scenario run via {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.actions.ScenariosWithScopeRunning}
   * or opening an image preview editor.</p>
   *
   * @param clickedNode the {@link DefaultMutableTreeNode} on which the action should be performed.
   * @param fileEditor the {@link XmlPreviewFileEditor} of scenario UI builder which is used.
   */
  default void execute(MouseEvent e, DefaultMutableTreeNode clickedNode, XmlPreviewFileEditor fileEditor) {

  }

  default Optional<String> getToolTipText() {
    return Optional.empty();
  }

}