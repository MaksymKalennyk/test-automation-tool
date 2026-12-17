// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions;

import com.intellij.ide.actions.login.dialog.LoginDialog;
import com.intellij.ide.actions.login.dialog.LogoutDialog;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.RightAlignedToolbarAction;
import com.intellij.openapi.actionSystem.ex.AnActionListener;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import org.jetbrains.annotations.NotNull;

public class UserInfoAction extends AnAction implements RightAlignedToolbarAction, DumbAware, AnActionListener {

  private final LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();

  @Override
  public void actionPerformed(@NotNull AnActionEvent e) {
    if (!loginDetailsKeeper.getIsLoggedIn()) {
      createLoginDialog();
    } else {
      createLogoutDialog();
    }
  }

  @Override
  public @NotNull ActionUpdateThread getActionUpdateThread() {
    return ActionUpdateThread.EDT;
  }

  private static void createLogoutDialog() {
    LogoutDialog logoutDialog = new LogoutDialog();
    logoutDialog.show();
  }

  private static void createLoginDialog() {
    LoginDialog loginDialog = new LoginDialog();
    loginDialog.show();
  }
}
