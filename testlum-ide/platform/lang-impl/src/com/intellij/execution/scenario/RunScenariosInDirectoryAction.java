// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.execution.scenario;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.actions.ScenariosWithScopeRunning;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class RunScenariosInDirectoryAction extends AnAction {

  @Override
  public void actionPerformed(final @NotNull AnActionEvent e) {
    VirtualFile actionTarget = e.getData(CommonDataKeys.VIRTUAL_FILE);
    if (actionTarget == null) {
      return;
    }
    String targetAbsolutePath = actionTarget.getPath();
    ScenariosWithScopeRunning runner = Objects.requireNonNull(e.getProject()).getService(ScenariosWithScopeRunning.class);
    String scenarioScope = runner.determineScenarioScope(targetAbsolutePath, false);
    runner.runScenariosWithScopeAction(scenarioScope);
  }

  @Override
  public void update(final @NotNull AnActionEvent e) {
    if (LoginDetailsKeeper.getInstance().isHasActiveSubscription() || LoginDetailsKeeper.getInstance().isTrialActive()) {
      VirtualFile targetVirtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE);
      if (targetVirtualFile == null) {
        return;
      }
      String targetActionPath = targetVirtualFile.getPath();
      e.getPresentation().setEnabledAndVisible(targetActionPath.contains("scenarios") && !targetActionPath.endsWith("scenarios"));
    } else {
      e.getPresentation().setEnabled(false);
    }
  }

  @Override
  public @NotNull ActionUpdateThread getActionUpdateThread() {
    return ActionUpdateThread.BGT;
  }
}

