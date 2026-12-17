// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto;

public class SubscriptionValidationResult {

  private final boolean isValid;
  private final String message;

  public SubscriptionValidationResult(final boolean isValid, final String message) {
    this.isValid = isValid;
    this.message = message;
  }

  public boolean isValid() {
    return isValid;
  }

  public String getMessage() {
    return message;
  }
}
