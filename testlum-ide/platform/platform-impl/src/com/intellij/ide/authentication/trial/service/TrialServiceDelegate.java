// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.trial.service;

import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.PromoCodeResponse;

import java.util.Optional;

public interface TrialServiceDelegate {

  boolean activateTrial();

  void checkTrialSubscriptionDetails();

  Optional<PromoCodeResponse> sendCreatePromoCodeRequest(LoginDetailsKeeper loginDetailsKeeper);

  void sendFindTrialOrCreateRequest();

}
