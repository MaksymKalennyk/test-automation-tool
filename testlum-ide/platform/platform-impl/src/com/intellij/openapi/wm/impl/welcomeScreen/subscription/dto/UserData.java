// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto;

public class UserData {

  public String email;
  public String fullName;
  public boolean isLoggedIn;
  public boolean isTrialActive;
  public boolean hasActiveSubscription;
  public String trialEndedAt;
  public String subscriptionEnd;
  public SubscriptionType subscriptionType;

  public UserData() {
  }

  public UserData(String email,
                  String fullName,
                  boolean isLoggedIn,
                  boolean isTrialActive,
                  boolean hasActiveSubscription,
                  String trialEndedAt,
                  String subscriptionEnd,
                  SubscriptionType subscriptionType) {
    this.email = email;
    this.fullName = fullName;
    this.isLoggedIn = isLoggedIn;
    this.isTrialActive = isTrialActive;
    this.hasActiveSubscription = hasActiveSubscription;
    this.trialEndedAt = trialEndedAt;
    this.subscriptionEnd = subscriptionEnd;
    this.subscriptionType = subscriptionType;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public boolean isLoggedIn() {
    return isLoggedIn;
  }

  public void setLoggedIn(boolean loggedIn) {
    isLoggedIn = loggedIn;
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

  public String getTrialEndedAt() {
    return trialEndedAt;
  }

  public void setTrialEndedAt(String trialEndedAt) {
    this.trialEndedAt = trialEndedAt;
  }

  public String getSubscriptionEnd() {
    return subscriptionEnd;
  }

  public void setSubscriptionEnd(String subscriptionEnd) {
    this.subscriptionEnd = subscriptionEnd;
  }

  public SubscriptionType getSubscriptionType() {
    return subscriptionType;
  }

  public void setSubscriptionType(SubscriptionType subscriptionType) {
    this.subscriptionType = subscriptionType;
  }
}
