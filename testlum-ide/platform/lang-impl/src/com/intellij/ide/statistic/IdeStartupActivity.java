// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.statistic;

import com.intellij.ide.AppLifecycleListener;
import com.intellij.ide.authentication.subscription.notify.SseSubscriptionService;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.ide.recorder.http.RequestSender;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionDetailsResponse;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionValidationResult;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.validator.SubscriptionValidator;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public class IdeStartupActivity implements AppLifecycleListener {

  private final RequestSender requestSender = new RequestSender();

  @Override
  public void appFrameCreated(@NotNull List<String> commandLineArgs) {
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    ApplicationManager.getApplication().executeOnPooledThread(() -> {
      com.intellij.ide.authentication.http.RequestSender.sendIdeEventRequest("IDE_LAUNCH");
      requestSender.sendFindTrialOrCreateRequest();
      if (loginDetailsKeeper.getIsLoggedIn()) {
        checkSubscriptionFromAPI(loginDetailsKeeper);
        ApplicationManager.getApplication().invokeLater(() -> {
          ApplicationManager.getApplication().getService(SseSubscriptionService.class).startListening(false);
        });
      }
    });
  }

  private void checkSubscriptionFromAPI(final LoginDetailsKeeper loginDetailsKeeper) {
    System.out.println("check subscription");
    SubscriptionDetailsResponse subscriptionDetailsResponse = requestSender.sendSubscriptionCheckRequest(loginDetailsKeeper.getEmail());
    SubscriptionValidationResult validationResult = SubscriptionValidator.validateSubscription(subscriptionDetailsResponse);
    if (validationResult == null) {
      disableSubscriptionInternally();
    } else {
      setSubscriptionDataInternally(subscriptionDetailsResponse, validationResult);
      SubscriptionNotificationHolder.setPendingMessage(validationResult.getMessage());
    }
  }

  private static void setSubscriptionDataInternally(final SubscriptionDetailsResponse subscriptionDetailsResponse,
                                                    final SubscriptionValidationResult validationResult) {
    SubscriptionType type = SubscriptionType.fromValue(subscriptionDetailsResponse.getBody().getStatus());
    LocalDateTime expiredAt = LocalDateTime.parse(subscriptionDetailsResponse.getBody().getExpiredAt());
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    LoginDetailsKeeper.updateLoginDetails(
      loginDetailsKeeper.getEmail(),
      loginDetailsKeeper.getFullName(),
      loginDetailsKeeper.getIsLoggedIn(),
      loginDetailsKeeper.isTrialActive(),
      validationResult.isValid(),
      loginDetailsKeeper.getTrialEndedAt(),
      expiredAt,
      type
    );
  }

  private static void disableSubscriptionInternally() {
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    LoginDetailsKeeper.updateLoginDetails(
      loginDetailsKeeper.getEmail(),
      loginDetailsKeeper.getFullName(),
      loginDetailsKeeper.getIsLoggedIn(),
      loginDetailsKeeper.isTrialActive(),
      false,
      loginDetailsKeeper.getTrialEndedAt(),
      null,
      null
    );
  }

  @Override
  public void appWillBeClosed(boolean isRestart) {
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    if (loginDetailsKeeper.getIsLoggedIn()) {
      ApplicationManager.getApplication().getService(SseSubscriptionService.class).stopListening();
    }
  }
}
