// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.statistic;

import java.util.concurrent.atomic.AtomicReference;

public final class SubscriptionNotificationHolder {
  private static final AtomicReference<String> PENDING = new AtomicReference<>();

  public static void setPendingMessage(String message) {
    PENDING.set(message);
  }

  public static String consumePendingMessage() {
    return PENDING.getAndSet(null);
  }
}
