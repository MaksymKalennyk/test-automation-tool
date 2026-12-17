// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.util;

import com.intellij.ide.BrowserUtil;
import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.ide.authentication.subscription.dialog.SubscriptionDialog;
import com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionDialogManager;
import com.intellij.notification.Notification;
import com.intellij.notification.NotificationGroup;
import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;

import javax.swing.*;

import java.time.LocalDateTime;

import static com.intellij.ide.authentication.http.HttpUtil.INVOICES_URL;
import static com.intellij.ide.authentication.http.HttpUtil.PRICING_PAGE_WITH_AUTHENTICATION_FLOW_URL;

public final class ActionsUtil {

  public static Runnable getActivateSubscriptionFlowAction() {
    return () -> {
      ApplicationManager.getApplication().invokeLater(() -> {
        SubscriptionDialog subscriptionDialog = SubscriptionDialogManager.getInstance().createSubscriptionDialog();
        if (!LoginDetailsKeeper.getInstance().getIsLoggedIn()) {
          subscriptionDialog.performLogin(PRICING_PAGE_WITH_AUTHENTICATION_FLOW_URL);
        }
        else {
          ApplicationManager.getApplication().executeOnPooledThread(() ->
            RequestSender.redirectUserWithPromoCodeFlow(PRICING_PAGE_WITH_AUTHENTICATION_FLOW_URL));
        }
        subscriptionDialog.setModal(false);
        subscriptionDialog.show();
      }, ModalityState.NON_MODAL);
    };
  }

  public static Runnable getRedirectToManageSubscriptionPageAction() {
    return () -> {
      BuildOptionsDelegate optionsService = ApplicationManager.getApplication().getService(BuildOptionsDelegate.class);
      if (optionsService != null) {
        BrowserUtil.browse(optionsService.getTestlumFrontendBaseUrl().concat(INVOICES_URL));
      }
    };
  }

  public static Runnable getShowManageSubscriptionDialogAction() {
    return () -> {
      System.out.println("~~~~ getShowManageSubscriptionDialogAction openOrRefreshDialog(): refresh UI");
      SubscriptionDialogManager.getInstance().openOrRefreshDialog();
    };
  }

  public static void showAuthenticationCodeErrorMessage() {
    ApplicationManager.getApplication().invokeLater(() ->
       Messages.showErrorDialog("Error in authentication. Please, try again", "Authentication Error"));
  }

  public static void showActivationCodeErrorMessage() {
    ApplicationManager.getApplication().invokeLater(() ->
      Messages.showErrorDialog("Activation code is not valid", "Activation Error"));
  }

  public static void logoutAction() {
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    if (loginDetailsKeeper.isTrialActive()) {
      setTrialSubscriptionInternally(loginDetailsKeeper);
    } else {
      logoutUserInternally(loginDetailsKeeper);
    }
  }

  private static void setTrialSubscriptionInternally(final LoginDetailsKeeper loginDetailsKeeper) {
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime trialEndedAt = loginDetailsKeeper.getTrialEndedAt();
    boolean isTrialActive = trialEndedAt != null && !now.isAfter(trialEndedAt);
    LoginDetailsKeeper.updateLoginDetails(
      loginDetailsKeeper.getEmail(),
      loginDetailsKeeper.getFullName(),
      false,
      isTrialActive,
      false,
      trialEndedAt,
      null,
      null
    );
  }

  private static void logoutUserInternally(final LoginDetailsKeeper loginDetailsKeeper) {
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
  }
}
