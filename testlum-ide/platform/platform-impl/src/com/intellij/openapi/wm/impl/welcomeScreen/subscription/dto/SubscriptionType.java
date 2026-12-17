// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto;

public enum SubscriptionType {

  TRIALING(true, "Trialing", "You’re currently on a free trial. You have %d day(s) remaining. Enjoy full access while it lasts!"),
  ACTIVE(true, "Active", "Your subscription is active. You have %d day(s) left before renewal or expiration. Thank you for being with us!"),
  PAYMENT_CANCELED(true, "Payment_canceled",
                   "Your payment was canceled. But your subscription is still valid for %d more day(s). Please resolve the issue to avoid interruption"),
  TRIAL_CANCELED(true, "Trial_canceled",
                 "Your trial was canceled. But you still have access for %d more day(s). Upgrade to continue enjoying our features"),
  PAID(false, "Paid",
       "Your payment was received, but your subscription is no longer active. Please check your account or contact support."),
  UNPAID(false, "Unpaid", "Your subscription has expired due to an unpaid invoice. Please update your payment method to regain access."),
  CANCELED(false, "Canceled", "Your subscription was canceled. Reactivate your plan to restore full access."),
  TRIAL_END(false, "Trial_end", "%s"),
  TRIAL_ONE_WEEK_LEFT(true, "Trialing", "You're currently on a free trial. <br/>You have 7 days remaining. Enjoy full access while it lasts!"),
  TRIAL_THREE_DAYS_LEFT(true, "Trialing", "Your trial will end in 3 days. <br/>Subscribe today to avoid losing access."),
  TRIAL_ONE_DAY_LEFT(true, "Trialing", "Your trial ends tomorrow. <br/>Don’t miss out, upgrade now.");

  private final boolean isValid;
  private final String name;
  private final String message;


  SubscriptionType(final boolean isValid, final String name, final String message) {
    this.isValid = isValid;
    this.name = name;
    this.message = message;
  }

  public static SubscriptionType fromValue(final String v) {
    return switch (v) {
      case "Trialing" -> TRIALING;
      case "Active" -> ACTIVE;
      case "Payment_canceled" -> PAYMENT_CANCELED;
      case "Trial_canceled" -> TRIAL_CANCELED;
      case "Paid" -> PAID;
      case "Unpaid" -> UNPAID;
      case "Canceled" -> CANCELED;
      case "Trial_end" -> TRIAL_END;
      default -> null;
    };
  }

  public String formatMessage(int daysLeft) {
    if (!this.message.contains("%d")) {
      return this.message;
    }

    if (daysLeft == 0) {
      int firstDot = message.indexOf('.');
      int lastDot = message.lastIndexOf('.');

      if (firstDot != -1 && lastDot != -1 && firstDot != lastDot) {
        String prefix = message.substring(0, firstDot + 1).trim();
        String suffix = message.substring(lastDot).trim();
        return prefix + " This is your last day of access" + suffix;
      } else {
        return "This is your last day of access.";
      }

    } else if (daysLeft == 1) {
      return this.message.replace("%d day(s)", "1 day").replace("%d more day(s)", "1 day");
    } else {
      return String.format(this.message, daysLeft);
    }
  }

  public boolean isValid() {
    return isValid;
  }

  public String getName() {
    return name;
  }

  public String getMessage() {
    return message;
  }
}
