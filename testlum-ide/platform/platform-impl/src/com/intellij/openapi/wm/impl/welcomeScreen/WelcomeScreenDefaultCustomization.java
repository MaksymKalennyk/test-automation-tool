// Copyright 2000-2020 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.openapi.wm.impl.welcomeScreen;

import com.intellij.icons.AllIcons;
import com.intellij.ide.ManageSubscriptionAction;
import com.intellij.ide.WelcomeScreenLoginAction;
import com.intellij.idea.ActionsBundle;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.IdeActions;
import com.intellij.openapi.wm.WelcomeScreenCustomization;
import com.intellij.ui.ExperimentalUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.intellij.openapi.wm.impl.welcomeScreen.WelcomeScreenComponentFactory.createShowPopupAction;

public class WelcomeScreenDefaultCustomization implements WelcomeScreenCustomization {

  @Override
  public @Nullable List<AnAction> createQuickAccessActions(@NotNull Disposable parentDisposable) {
    return List.of( getOptionsAction(), getManageAccountAction());
  }

  private static @NotNull AnAction getOptionsAction() {
    AnAction result = createShowPopupAction(IdeActions.GROUP_WELCOME_SCREEN_OPTIONS);
    result.getTemplatePresentation().setText(ActionsBundle.groupText(IdeActions.GROUP_WELCOME_SCREEN_OPTIONS));
    result.getTemplatePresentation().setIcon(ExperimentalUI.isNewUI() ? AllIcons.General.Settings : AllIcons.General.GearHover);
    return result;
  }

  private static @NotNull AnAction getManageAccountAction() {
    AnAction loginResult = new WelcomeScreenLoginAction();
    loginResult.getTemplatePresentation().setText(ActionsBundle.groupText(IdeActions.GROUP_WELCOME_SCREEN_MANAGE_SUBSCRIPTION));
    loginResult.getTemplatePresentation().setIcon(AllIcons.Testlum.Icons.Login);
    return loginResult;
  }
}
