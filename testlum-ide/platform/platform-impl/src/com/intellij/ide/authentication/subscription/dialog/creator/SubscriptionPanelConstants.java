// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dialog.creator;

import com.intellij.ui.JBColor;

import java.awt.*;

public final class SubscriptionPanelConstants {

  // Labels
  public static final String PRO_LABEL = "PRO";
  public static final String TRIAL_PERIOD_LABEL = "Trial period";
  public static final String INACTIVE_LABEL = "Inactive";

  // Label colors
  public static final JBColor TRIAL_PERIOD_BG_LABEL_COLOR = new JBColor(
    new Color(253, 131, 0, 28),
    new Color(253, 131, 0, 28));
  public static final JBColor TRIAL_PERIOD_FG_LABEL_COLOR = new JBColor(
    new Color(253, 131, 0),
    new Color(253, 131, 0));
  public static final JBColor INACTIVE_STATUS_BG_LABEL_COLOR = new JBColor(new Color(30, 35, 33), new Color(30, 35, 33));
  public static final JBColor INACTIVE_STATUS_FG_LABEL_COLOR = new JBColor(new Color(195, 214, 207), new Color(195, 214, 207));

  public static final JBColor PRO_SUBSCRIPTION_BG_COLOR = new JBColor(new Color(38, 68, 55), new Color(38, 68, 55));
  public static final JBColor PRO_SUBSCRIPTION_FG_COLOR = new JBColor(new Color(21, 171, 116), new Color(21, 171, 116));

  // Card layout
  public static final String ACCOUNT_CARD = "ACCOUNT";
  public static final String KEY_CARD = "KEY";

  // Labels
  public static final String ACCOUNT_LOGIN_TYPE_BUTTON = "Testlum account";
  public static final String ACTIVATION_KEY_LOGIN_TYPE_BUTTON = "Activation key";
  public static final String ACCOUNT_AUTH_TYPE_DESCRIPTION = "Login to activate a subscription from your Testlum account";
  public static final String ACCOUNT_LOGIN_TYPE_BUTTON_TEXT = "Go to Testlum account";
  public static final String NO_ACTIVE_SUBSCRIPTION_LABEL = "No active subscription";
  public static final String MANAGE_SUBSCRIPTION_BUTTON_LABEL = "Manage subscription";
  public static final String NO_ACTIVE_SUBSCRIPTION_FOUND_LABEL = "No active subscription found";
  public static final String ACTIVATION_CODE_TEXT_AREA_PLACEHOLDER = "Paste activation code here";
  public static final String ACTIVATE_CODE_BUTTON_TEXT = "Activate";
}
