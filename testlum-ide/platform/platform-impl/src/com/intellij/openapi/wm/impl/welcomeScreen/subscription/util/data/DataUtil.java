// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.data;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class DataUtil {

  public static final String ACTIVE_MEMBER_STATUS = "ACTIVE";

  public static final String MEMBER_NOT_ACTIVE_MESSAGE = "Member is not active";

  public static long countSubscriptionDaysLeft(final LocalDateTime expiredAt) {
    if (expiredAt == null) {
      return -1;
    }
    ZonedDateTime expirationUtc = expiredAt.atZone(ZoneOffset.UTC);
    ZonedDateTime nowUtc = ZonedDateTime.now(ZoneOffset.UTC);
    return ChronoUnit.DAYS.between(nowUtc.toLocalDate(), expirationUtc.toLocalDate());
  }

}
