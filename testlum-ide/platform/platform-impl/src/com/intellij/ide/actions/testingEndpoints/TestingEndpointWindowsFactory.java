// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.testingEndpoints;

import com.intellij.ide.authentication.util.BuildOptionsDelegate;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import org.jetbrains.annotations.NotNull;

public final class TestingEndpointWindowsFactory implements ToolWindowFactory, DumbAware {
  @Override
  public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {

    TestingEndpointPanelCreator panelCreator = new TestingEndpointPanelCreator();
    JBScrollPane scrollPane = panelCreator.createMainScrollPane();

    ContentFactory contentFactory = ApplicationManager.getApplication().getService(ContentFactory.class);
    Content content = contentFactory.createContent(scrollPane, "", false);
    toolWindow.getContentManager().addContent(content);
  }

  @Override
  public boolean isApplicable(@NotNull Project project) {
    BuildOptionsDelegate buildOptions = ApplicationManager.getApplication().getService(BuildOptionsDelegate.class);
    return buildOptions.getEnableTestingTools();
  }
}
