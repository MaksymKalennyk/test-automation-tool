// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide;

import com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionDialogManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import org.jetbrains.annotations.NotNull;

public class WelcomeScreenLoginAction extends AnAction {

  public WelcomeScreenLoginAction() {
    super("Manage subscription");
  }

  @Override
  public void actionPerformed(@NotNull AnActionEvent e) {
    System.out.println("~~~~ WelcomeScreenLoginAction openOrRefreshDialog(): refresh UI");
    SubscriptionDialogManager.getInstance().openOrRefreshDialog();
  }
}
