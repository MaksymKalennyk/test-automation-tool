// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.service;

public interface AuthenticationService {

  void loginUser(Runnable updateUiAction, String redirectUrl);

  void loginUserWithActivationCode(String activationCode, Runnable updateUiAction);

  boolean checkSubscriptionRequest(String accessToken);
}
