// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.Comment;
import com.intellij.openapi.options.FontSize;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.ui.UIUtil;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class ScenarioRenderer extends DefaultTagRenderer {

  @Override
  public Component createAttributesComponent(DefaultMutableTreeNode uiTreeNode) {
    return BasicComponentFactory.transparent();
  }

  @Override
  protected JPanel addCommentToComponent(Node xmlNode, JComponent component) {

    JPanel panel = BasicComponentFactory.transparent();
    panel.setLayout(new SpringLayout());
    SpringLayout layout = (SpringLayout)panel.getLayout();
    panel.setPreferredSize(component.getPreferredSize());

    VirtualFile file = fileEditor.getFile();
    String scenarioDir = file.getParent().getName();
    StringBuilder stringBuilder = new StringBuilder();
    int addedRows = 0;
    stringBuilder.append("Name: ").append(scenarioDir).append("\n");
    addedRows++;

    try {
      Path path = Paths.get(file.getPath());
      BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class);
      FileTime creationTime = attributes.creationTime();
      String formattedCreationTime = getFormattedTime(creationTime);
      stringBuilder.append("Created at: ").append(formattedCreationTime);
      addedRows++;
    } catch (Exception e) {
    }


    Comment comment = new Comment(stringBuilder.toString(), addedRows, 50);
    comment.setFont(UIUtil.getLabelFont().deriveFont(Font.PLAIN, FontSize.X_SMALL.getSize()));
    panel.add(comment);
    layout.putConstraint(SpringLayout.NORTH, comment, panel.getPreferredSize().height / 2 - comment.getFont().getSize() * addedRows, SpringLayout.NORTH, panel);

    return panel;
  }

  private String getFormattedTime(FileTime creationTime) {
    return creationTime.toInstant().atZone(ZoneId.systemDefault())
      .toLocalDateTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
  }
}
