// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.login.dialog;

import com.intellij.ide.plugins.newui.UpdateButton;
import com.intellij.ide.recorder.http.RequestSender;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionDetailsResponse;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionValidationResult;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.validator.SubscriptionValidator;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPasswordField;
import com.intellij.ui.components.JBTextField;
import com.intellij.ui.components.panels.VerticalLayout;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

public class LoginDialog extends DialogWrapper {

  private final JBTextField usernameField = new JBTextField();
  private final JBPasswordField passwordField = new JBPasswordField();
  private final RequestSender requestSender = new RequestSender();

  public LoginDialog() {
    super(true);
    init();
    setTitle("Login");
    setOKButtonText("Log In");
  }

  @Override
  protected void doOKAction() {
    if (requestSender.sendLoginRequestToTestlumWebsite(usernameField.getText(), String.valueOf(passwordField.getPassword()))) {
      SubscriptionDetailsResponse subscriptionDetailsResponse = requestSender.sendSubscriptionCheckRequest(usernameField.getText());
      if (subscriptionDetailsResponse == null) {
        Messages.showErrorDialog("There is no active subscription in your account", "No active subscription");
      } else {
        SubscriptionValidationResult validationResult = SubscriptionValidator.validateSubscription(subscriptionDetailsResponse);
        if (validationResult == null) {
          Messages.showErrorDialog("Unable to login with provided credentials", "Bad Credentials");
        } else {
          if (validationResult.isValid()) {
            SubscriptionType type = SubscriptionType.fromValue(subscriptionDetailsResponse.getBody().getStatus());
            LocalDateTime expiredAt = LocalDateTime.parse(subscriptionDetailsResponse.getBody().getExpiredAt());
            LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
            LoginDetailsKeeper.updateLoginDetails(
              usernameField.getText(),
              loginDetailsKeeper.getFullName(),
              true,
              loginDetailsKeeper.isTrialActive(),
              true,
              loginDetailsKeeper.getTrialEndedAt(),
              expiredAt,
              type
            );
            Messages.showInfoMessage(
              String.format("You have successfully signed into your account. %s",  validationResult.getMessage()),
              "Login Successful");
            com.intellij.ide.authentication.http.RequestSender.sendIdeEventRequest("LOGIN_WITH_SUBSCRIPTION");
          } else {
            Messages.showErrorDialog(validationResult.getMessage(), "Subscription Required");
          }
        }
      }
    } else {
      Messages.showErrorDialog("Unable to login with provided credentials", "Bad Credentials");
    }
    super.doOKAction();
  }

  @Override
  protected @Nullable JComponent createCenterPanel() {
    JPanel loginPanel = new JPanel();
    loginPanel.setMinimumSize(new Dimension(300, 140));
    loginPanel.setLayout(new VerticalLayout(SwingConstants.CENTER));

    JBLabel usernameLabel = new JBLabel("Email/Phone Number", SwingConstants.CENTER);
    JBLabel passwordLabel = new JBLabel("Password", SwingConstants.CENTER);

    JButton loginButton = new UpdateButton();
    loginButton.setText("Login");
    loginPanel.add(Box.createVerticalStrut(20));
    loginPanel.add(usernameLabel);
    loginPanel.add(usernameField);
    loginPanel.add(Box.createVerticalStrut(20));
    loginPanel.add(passwordLabel);
    loginPanel.add(passwordField);
    loginPanel.add(Box.createVerticalStrut(20));

    return loginPanel;
  }
}
