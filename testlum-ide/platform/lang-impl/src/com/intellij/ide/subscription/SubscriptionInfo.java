// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.subscription;

public class SubscriptionInfo {
  private final boolean shouldNotify;
  private final String message;

  public SubscriptionInfo(boolean shouldNotify, String message) {
    this.shouldNotify = shouldNotify;
    this.message = message;
  }

  public boolean isShouldNotify() {
    return shouldNotify;
  }

  public String getMessage() {
    return message;
  }

  @Override
  public String toString() {
    return "SubscriptionInfo{" +
           "shouldNotify=" + shouldNotify +
           ", message='" + message + '\'' +
           '}';
  }
}