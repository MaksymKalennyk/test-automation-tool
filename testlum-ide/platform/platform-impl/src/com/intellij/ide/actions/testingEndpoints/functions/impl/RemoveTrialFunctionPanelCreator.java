// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.testingEndpoints.functions.impl;

import com.intellij.icons.AllIcons;
import com.intellij.ide.actions.testingEndpoints.functions.AbstractFunctionPanelCreator;
import com.intellij.ide.actions.testingEndpoints.TestingEndpointsRequestSender;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.ui.components.JBPanel;

import javax.swing.*;

public final class RemoveTrialFunctionPanelCreator extends AbstractFunctionPanelCreator {

  private static final String REMOVE_TRIAL_LABEL = "Remove Trial for Client Device";
  private static final String REMOVE_TRIAL_BUTTON = "Remove trial";

  @Override
  public JBPanel<?> createContentPanel() {
    return new JBPanel<>();
  }

  @Override
  public String getFunctionLabel() {
    return REMOVE_TRIAL_LABEL;
  }

  @Override
  public JBPanel<?> createSouthPanel() {
    JBPanel<?> southPanel = new JBPanel<>();
    JButton deleteButton = createRemoveButton();
    southPanel.add(deleteButton);
    return southPanel;
  }

  private JButton createRemoveButton() {
    JButton removeButton = new JButton(REMOVE_TRIAL_BUTTON);
    removeButton.addActionListener(e -> {
      int dialogResponse = showConfirmationDialog();
      if (dialogResponse == Messages.OK) {
        TestingEndpointsRequestSender.sendRemoveTrialByClientUuid();
        cleanUpTrialSubscriptionInternally();
        showExitIdePopup();
      }
    });
    return removeButton;
  }

  private static int showConfirmationDialog() {
    return Messages.showOkCancelDialog(
      "Remove trial for client?", "Remove Trial",
      "OK", "Cancel", AllIcons.General.BalloonInformation);
  }

  private static void showExitIdePopup() {
    int result = Messages.showYesNoDialog(
      "To reset trial, you need to exit Testlum. Exit it?",
      "Exit IDE", "Exit", "Later",
      Messages.getQuestionIcon()
    );

    if (result == Messages.YES) {
      ApplicationManager.getApplication().exit();
    }
  }

  private static void cleanUpTrialSubscriptionInternally() {
    LoginDetailsKeeper.updateLoginDetails(
      LoginDetailsKeeper.getInstance().getEmail(),
      LoginDetailsKeeper.getInstance().getFullName(),
      LoginDetailsKeeper.getInstance().isHasActiveSubscription(),
      false,
      LoginDetailsKeeper.getInstance().isHasActiveSubscription(),
      null,
      LoginDetailsKeeper.getInstance().getSubscriptionEnd(),
      LoginDetailsKeeper.getInstance().getSubscriptionType()
    );
  }
}
