// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.login.dialog;

import com.intellij.ide.DataManager;
import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.data.DataUtil;
import org.jetbrains.annotations.Nullable;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDateTime;

public class LogoutDialog extends DialogWrapper {

  private static final LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();

  public LogoutDialog() {
    super(true);
    init();
    setTitle("Logout");
    setOKButtonText("Logout");
  }

  @Override
  protected void doOKAction() {
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    RequestSender.sendIdeEventRequest("LOGOUT_WITH_SUBSCRIPTION");
    LoginDetailsKeeper.updateLoginDetails(
      loginDetailsKeeper.getEmail(),
      loginDetailsKeeper.getFullName(),
      false,
      loginDetailsKeeper.isTrialActive(),
      false,
      loginDetailsKeeper.getTrialEndedAt(),
      null,
      null
    );

    String recorderActionId = "RunRecorderActions";
    AnAction recorderAction = ActionManager.getInstance().getAction(recorderActionId);

    if (recorderAction != null) {
      DataContext dataContext = DataManager.getInstance().getDataContext();
      AnActionEvent event = AnActionEvent.createFromAnAction(recorderAction, null, "logoutDialog", dataContext);
      recorderAction.actionPerformed(event);
    } else {
      System.out.println("Action not found: " + recorderActionId);
    }

    super.doOKAction();
  }

  @Override
  protected @Nullable JComponent createCenterPanel() {
    JPanel logoutPanel = new JPanel();
    logoutPanel.setMinimumSize(new Dimension(500, 180));
    logoutPanel.setLayout(new BoxLayout(logoutPanel, BoxLayout.Y_AXIS));

    JLabel welcomeLabel = new JLabel(
      String.format("Welcome, %s.", loginDetailsKeeper.getEmail()));
    welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel welcomeLabel2 = new JLabel("You have successfully signed into your account!");
    welcomeLabel2.setAlignmentX(Component.CENTER_ALIGNMENT);

    SubscriptionType subscriptionType = loginDetailsKeeper.getSubscriptionType();
    LocalDateTime subscriptionEnd = loginDetailsKeeper.getSubscriptionEnd();
    long daysLeft = DataUtil.countSubscriptionDaysLeft(subscriptionEnd);
    if (daysLeft < 0) {
      daysLeft = 0;
    }
    JLabel infoLabel = new JLabel(subscriptionType.formatMessage((int)daysLeft));
    infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    logoutPanel.add(Box.createVerticalGlue());
    logoutPanel.add(welcomeLabel);
    logoutPanel.add(Box.createVerticalStrut(20));
    logoutPanel.add(welcomeLabel2);
    logoutPanel.add(Box.createVerticalStrut(20));
    logoutPanel.add(infoLabel);
    logoutPanel.add(Box.createVerticalGlue());

    return logoutPanel;
  }
}
