// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription;

import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.UserData;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.file.FileReader.isLoginDetailsFileEmpty;
import static com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.file.FileReader.readLoginDetailsFromFile;
import static com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.file.FileWriter.updateLoginDetailsInSystemFile;

public class LoginDetailsKeeper {

  private static volatile LoginDetailsKeeper INSTANCE;
  public static final String USER_DETAILS_FILE_NAME = "user_data.enc";
  private String email;
  private String fullName;
  private boolean isLoggedIn;
  private boolean isTrialActive;
  private boolean hasActiveSubscription;
  private LocalDateTime trialEndedAt;
  private LocalDateTime subscriptionEnd;
  private SubscriptionType subscriptionType;
  private final List<Runnable> listeners = new ArrayList<>();

  private LoginDetailsKeeper() {

  }

  public static LoginDetailsKeeper getInstance() {
    LoginDetailsKeeper result = INSTANCE;
    if (result != null) {
      return result;
    }
    synchronized (LoginDetailsKeeper.class) {
      if (INSTANCE == null) {
        INSTANCE = new LoginDetailsKeeper();
        if (!isLoginDetailsFileEmpty(USER_DETAILS_FILE_NAME)) {
          UserData userData = readLoginDetailsFromFile(USER_DETAILS_FILE_NAME);
          if (userData != null) {
            INSTANCE.setEmail(userData.getEmail());
            INSTANCE.setFullName(userData.getFullName());
            INSTANCE.setIsLoggedIn(userData.isLoggedIn());
            INSTANCE.setTrialActive(userData.isTrialActive());
            INSTANCE.setHasActiveSubscription(userData.isHasActiveSubscription());
            String trialEndedAt = userData.getTrialEndedAt();
            INSTANCE.setTrialEndedAt(
              trialEndedAt == null || trialEndedAt.trim().isEmpty() ? null : LocalDateTime.parse(trialEndedAt));
            String subscriptionEnd = userData.getSubscriptionEnd();
            INSTANCE.setSubscriptionEnd(
              subscriptionEnd == null || subscriptionEnd.trim().isEmpty() ? null : LocalDateTime.parse(subscriptionEnd));

            INSTANCE.setSubscriptionType(userData.getSubscriptionType());
          }
        }
      }
      return INSTANCE;
    }
  }

  public static void updateLoginDetails(final String email, final boolean isLoggedIn, final boolean hasActiveSubscription,
                                        final LocalDateTime subscriptionEnd, final SubscriptionType subscriptionType) {
    INSTANCE.setEmail(email);
    INSTANCE.setIsLoggedIn(isLoggedIn);
    INSTANCE.setHasActiveSubscription(hasActiveSubscription);
    INSTANCE.setSubscriptionEnd(subscriptionEnd);
    INSTANCE.setSubscriptionType(subscriptionType);
    updateLoginDetailsInSystemFile(USER_DETAILS_FILE_NAME);
    INSTANCE.notifyListeners();
  }

  public static void updateLoginDetails(final String email,
                                        final String fullName,
                                        final boolean isLoggedIn,
                                        final boolean isTrialActive,
                                        final boolean hasActiveSubscription,
                                        final LocalDateTime trialEndedAt,
                                        final LocalDateTime subscriptionEnd,
                                        final SubscriptionType subscriptionType) {
    INSTANCE.setEmail(email);
    INSTANCE.setFullName(fullName);
    INSTANCE.setIsLoggedIn(isLoggedIn);
    INSTANCE.setTrialActive(isTrialActive);
    INSTANCE.setHasActiveSubscription(hasActiveSubscription);
    INSTANCE.setTrialEndedAt(trialEndedAt);
    INSTANCE.setSubscriptionEnd(subscriptionEnd);
    INSTANCE.setSubscriptionType(subscriptionType);
    updateLoginDetailsInSystemFile(USER_DETAILS_FILE_NAME);
    INSTANCE.notifyListeners();
  }

  public void addLoginStatusListener(Runnable listener) {
    listeners.add(listener);
  }

  private void notifyListeners() {
    for (Runnable listener : listeners) listener.run();
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public boolean getIsLoggedIn() {
    return isLoggedIn;
  }

  public void setIsLoggedIn(boolean isLoggedIn) {
    this.isLoggedIn = isLoggedIn;
  }

  public boolean isTrialActive() {
    return isTrialActive;
  }

  public void setTrialActive(boolean trialActive) {
    isTrialActive = trialActive;
  }

  public boolean isHasActiveSubscription() {
    return hasActiveSubscription;
  }

  public void setHasActiveSubscription(boolean hasActiveSubscription) {
    this.hasActiveSubscription = hasActiveSubscription;
  }

  public LocalDateTime getSubscriptionEnd() {
    return subscriptionEnd;
  }

  public void setSubscriptionEnd(LocalDateTime subscriptionEnd) {
    this.subscriptionEnd = subscriptionEnd;
  }

  public SubscriptionType getSubscriptionType() {
    return subscriptionType;
  }

  public void setSubscriptionType(SubscriptionType subscriptionType) {
    this.subscriptionType = subscriptionType;
  }

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public LocalDateTime getTrialEndedAt() {
    return trialEndedAt;
  }

  public void setTrialEndedAt(LocalDateTime trialEndedAt) {
    this.trialEndedAt = trialEndedAt;
  }
}
