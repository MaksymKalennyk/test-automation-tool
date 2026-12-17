// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.validator;

import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionDetailsResponse;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionValidationResult;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.data.DataUtil;

import java.time.LocalDateTime;

public class SubscriptionValidator {

  public static SubscriptionValidationResult validateSubscription(final SubscriptionDetailsResponse response) {
    if (response == null || response.getBody() == null)  {
      return null;
    }
    boolean activeMember = DataUtil.ACTIVE_MEMBER_STATUS.equals(response.getBody().getMemberStatus());
    if (!activeMember) {
      return new SubscriptionValidationResult(false, DataUtil.MEMBER_NOT_ACTIVE_MESSAGE);
    }
    SubscriptionType type = SubscriptionType.fromValue(response.getBody().getStatus());
    if (type == null) {
      return null;
    }
    if (type.isValid()) {
      String expiredAtRaw = response.getBody().getExpiredAt();
      LocalDateTime expiredAt = LocalDateTime.parse(expiredAtRaw);
      long daysLeft = DataUtil.countSubscriptionDaysLeft(expiredAt);
      if (daysLeft < 0) {
        daysLeft = 0;
      }
      return new SubscriptionValidationResult(true, type.formatMessage((int)daysLeft));
    }
    return new SubscriptionValidationResult(false, type.getMessage());
  }

}
