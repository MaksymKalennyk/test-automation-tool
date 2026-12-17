// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.subscription;

import com.intellij.ide.authentication.util.NotificationScheduler;
import com.intellij.ide.statistic.SubscriptionNotificationHolder;
import com.intellij.ide.recorder.http.RequestSender;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.PathManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionDetailsResponse;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionValidationResult;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.data.DataUtil;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.validator.SubscriptionValidator;
import com.intellij.util.Alarm;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

public class SubscriptionCheckStartupActivity implements ProjectActivity {

  private static final long ONE_DAY_MILLIS = 24 * 60 * 60 * 1000L;
  private static final long ONE_HOUR_MILIS = 60 * 60 * 1000L;
  private static final long SIX_HOURS_MILLIS = 6 * 60 * 60 * 1000L;
  private static final long FIVE_MINUTES_MILLIS = 5 * 60 * 1000L;

  private final RequestSender requestSender = new RequestSender();

  @Override
  public @Nullable Object execute(@NotNull Project project, @NotNull Continuation<? super @NotNull Unit> $completion) {
    Alarm alarm = new Alarm(Alarm.ThreadToUse.POOLED_THREAD, project);
    TrialSubscriptionService trialSubscriptionService = ApplicationManager.getApplication().getService(TrialSubscriptionService.class);

    Runnable checkExpireDateInternallyTask = new Runnable() {
      @Override
      public void run() {
        LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
        LocalDateTime subscriptionEnd = loginDetailsKeeper.getSubscriptionEnd();
        long daysLeft = DataUtil.countSubscriptionDaysLeft(subscriptionEnd);
        if (daysLeft < 0) {
          if (wasLastSubscriptionCheckOneHourAgo()) {
            SubscriptionInfo info = checkPaidSubscriptionStatus();
            saveLastCheckTimestamp(System.currentTimeMillis());
            if (info.isShouldNotify()) {
              NotificationScheduler.getInstance().scheduleNotification(info.getMessage());
            }
          }
        }
        alarm.addRequest(this, FIVE_MINUTES_MILLIS);
      }
    };

    Runnable checkSubscriptionStatusFromWebsiteTask = new Runnable() {
      @Override
      public void run() {
        long lastCheck = loadLastCheckTimestamp();
        long now = System.currentTimeMillis();

        trialSubscriptionService.checkTrialSubscriptionDetails();

        if (now - lastCheck > ONE_DAY_MILLIS) {
          SubscriptionInfo info = checkPaidSubscriptionStatus();
          saveLastCheckTimestamp(now);

          if (info.isShouldNotify()) {
            NotificationScheduler.getInstance().scheduleNotification(info.getMessage());
          }
        }

        alarm.addRequest(this, SIX_HOURS_MILLIS);
      }
    };

    checkExpireDateInternallyTask.run();
    checkSubscriptionStatusFromWebsiteTask.run();
    showPendingNotification();
    return null;
  }

  private void showPendingNotification() {
    String pending = SubscriptionNotificationHolder.consumePendingMessage();
    if (pending != null) {
      NotificationScheduler.getInstance().scheduleNotification(pending);
    }
  }

  private boolean wasLastSubscriptionCheckOneHourAgo() {
    return System.currentTimeMillis() - loadLastCheckTimestamp() > ONE_HOUR_MILIS;
  }

  private SubscriptionInfo checkPaidSubscriptionStatus() {
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    if (!loginDetailsKeeper.getIsLoggedIn() && !loginDetailsKeeper.isTrialActive()) {
      return new SubscriptionInfo(!loginDetailsKeeper.isTrialActive(), "Login first to use full power of Testlum IDE");
    }
    SubscriptionDetailsResponse subscriptionDetailsResponse = requestSender.sendSubscriptionCheckRequest(loginDetailsKeeper.getEmail());
    System.out.println("subscriptionDetailsResponse = " + subscriptionDetailsResponse);
    SubscriptionValidationResult validationResult = SubscriptionValidator.validateSubscription(subscriptionDetailsResponse);
    if (validationResult == null) {
      if (loginDetailsKeeper.isTrialActive()) {
        return new SubscriptionInfo(true, "You're using free trial. Check your subscription details on website");
      } else {
        return new SubscriptionInfo(true, "You don't have the subscription. Check your subscription details on website");
      }
    }
    else {
      SubscriptionType type = SubscriptionType.fromValue(subscriptionDetailsResponse.getBody().getStatus());
      LocalDateTime expiredAt = LocalDateTime.parse(subscriptionDetailsResponse.getBody().getExpiredAt());
      if (validationResult.isValid()) {
        LoginDetailsKeeper.updateLoginDetails(loginDetailsKeeper.getEmail(), true, true, expiredAt, type);
        long daysLeft = DataUtil.countSubscriptionDaysLeft(expiredAt);
        return new SubscriptionInfo(daysLeft < 4, validationResult.getMessage());
      }
      else {
        LoginDetailsKeeper.updateLoginDetails(loginDetailsKeeper.getEmail(), false, false, expiredAt, type);
        return new SubscriptionInfo(true, validationResult.getMessage());
      }
    }
  }

  public static void saveLastCheckTimestamp(final long timestamp) {
    try {
      Path path = Paths.get(PathManager.getSystemPath(), "subscription-check.timestamp");
      Files.createDirectories(path.getParent());
      Files.writeString(path, String.valueOf(timestamp));
    }
    catch (IOException ignored) {

    }
  }

  public static long loadLastCheckTimestamp() {
    try {
      Path path = Paths.get(PathManager.getSystemPath(), "subscription-check.timestamp");
      if (Files.exists(path)) {
        String content = Files.readString(path);
        return Long.parseLong(content.trim());
      }
    }
    catch (Exception ignored) {

    }
    return 0L;
  }
}
