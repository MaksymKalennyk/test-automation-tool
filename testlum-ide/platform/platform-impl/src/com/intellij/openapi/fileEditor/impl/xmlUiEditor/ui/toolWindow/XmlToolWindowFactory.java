// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.toolWindow;

import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

// todo remove or implement ToolWindow via this class
// for more info please check https://plugins.jetbrains.com/docs/intellij/tool-window.html
public class XmlToolWindowFactory implements ToolWindowFactory, DumbAware {

  @Override
  public void init(@NotNull ToolWindow toolWindow) {
    ToolWindowFactory.super.init(toolWindow);
  }

  @Override
  public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
    JPanel panel = new JPanel();
    panel.add(new JLabel("Hello, World!"));
    panel.add(new JButton("Click Me"));

    ContentFactory contentFactory = ContentFactory.getInstance();
    Content content = contentFactory.createContent(panel, "TEST TOOL", false);
    toolWindow.getContentManager().addContent(content);
  }
}
