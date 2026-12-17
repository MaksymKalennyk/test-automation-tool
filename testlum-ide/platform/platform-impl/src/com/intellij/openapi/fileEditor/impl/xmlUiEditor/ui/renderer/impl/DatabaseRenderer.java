// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.AbstractTagRenderer;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.util.Arrays;

public class DatabaseRenderer extends AbstractTagRenderer {

  private static final String FILE_FIELD = "File*";

  private final String dbName;

  public DatabaseRenderer(String name) { dbName = name; }

  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get(dbName);
  }

  @Override
  public Component createAttributesComponent(DefaultMutableTreeNode uiTreeNode) {
    this.uiTreeNode = uiTreeNode;
    JBScrollPane renderedDatabaseComponent =(JBScrollPane) super.createAttributesComponent(uiTreeNode);
    JPanel panel = (JPanel) renderedDatabaseComponent.getViewport().getView();
    disableFileFieldForUserInput(panel);
    return renderedDatabaseComponent;
  }

  private void disableFileFieldForUserInput(JPanel panel) {
     Arrays.stream(panel.getComponents())
      .filter(c -> c instanceof LabeledTextField)
      .map(x -> (LabeledTextField) x)
      .filter(x -> x.getName().contains(FILE_FIELD))
       .forEach(field -> {
          field.setFocusable(false);
          field.setEditable(false);
        });
  }
}
