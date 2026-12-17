// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide;

import com.intellij.icons.ExpUiIcons;
import com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionDialogManager;
import com.intellij.ide.ui.SubscriptionIcon;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public class ManageSubscriptionAction extends AnAction {

  private static final int FIXED_ICON_WIDTH = 85;

  public ManageSubscriptionAction() {
    super(getIcon());
  }

  @Override
  public void update(@NotNull AnActionEvent e) {
    var presentation = e.getPresentation();
    presentation.setIcon(getIcon());
  }

  private static Icon getIcon() {
    boolean isTrialActive = LoginDetailsKeeper.getInstance().isTrialActive();
    boolean isLoggedIn = LoginDetailsKeeper.getInstance().getIsLoggedIn();
    boolean hasActiveSubscription = LoginDetailsKeeper.getInstance().isHasActiveSubscription();
    Icon icon = ExpUiIcons.Run.TrialEndedSubscription;
    if (isLoggedIn && hasActiveSubscription) {
      icon = ExpUiIcons.Run.ActiveSubscription;
    } else if (isTrialActive) {
      icon = ExpUiIcons.Run.TrialSubscription;
    }
    return new SubscriptionIcon(icon, FIXED_ICON_WIDTH);
  }

  @Override
  public void actionPerformed(@NotNull AnActionEvent e) {
    System.out.println("~~~~ ManageSubscriptionAction openOrRefreshDialog(): refresh UI");
    SubscriptionDialogManager.getInstance().openOrRefreshDialog();
    ActivityTracker.getInstance().inc();
  }
}
