// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;

import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;

/**
 * Renderer for {@link Tag} which draws it for different panels
 * (Palette panel, Attributes panel, XmlPreviewTree) of {@link XmlPreviewFileEditor}
 */
public interface TagRenderer {

  /**
   * Initializes renderer with required dependencies
   *
   * @param editor editor instance
   */
  void init(XmlPreviewFileEditor editor);

  /**
   * Creates a UI component used for representation of a {@link Tag} in Attributes panel
   * and providing to user ability to change tag's content and its attributes via UI
   *
   * @param treeNode
   * @return Component
   */
  Component createAttributesComponent(DefaultMutableTreeNode treeNode);

  /**
   * Creates a UI component used for representation of a {@link Tag} in {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree}
   *
   * @param treeNode
   * @param fileEditor
   * @param selected
   * @param isHovered
   * @param removeNodeAction - action which is called when <b>Bin</b> icon of a component is clicked
   * @return Component
   */
  Component createXmlTreeComponent(DefaultMutableTreeNode treeNode,
                                   boolean selected,
                                   boolean isHovered);
}
