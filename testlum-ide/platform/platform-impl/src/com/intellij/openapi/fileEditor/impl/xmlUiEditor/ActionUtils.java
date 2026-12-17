// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import com.intellij.ide.DataManager;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.project.Project;

public class ActionUtils {

  public static void runWriteCommandAction(Runnable action) {
    DataContext dataContext = DataManager.getInstance().getDataContext();
    Project project = dataContext.getData(CommonDataKeys.PROJECT);
    WriteCommandAction.runWriteCommandAction(project, action);
  }
}