// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.file;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.UserData;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.encryption.EncryptionUtils;

import java.io.File;
import java.nio.file.Files;

import static com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.file.FileUtil.getUserDataFile;

public class FileWriter {

  private static final ObjectMapper MAPPER = new ObjectMapper();

  public static void updateLoginDetailsInSystemFile(final String userDetailsFileName) {
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    String subscriptionEnd = loginDetailsKeeper.getSubscriptionEnd() == null ? "" : loginDetailsKeeper.getSubscriptionEnd().toString();
    String trialEndedAt = loginDetailsKeeper.getTrialEndedAt() == null ? "" : loginDetailsKeeper.getTrialEndedAt().toString();
    UserData userData = new UserData(
      loginDetailsKeeper.getEmail(),
      loginDetailsKeeper.getFullName(),
      loginDetailsKeeper.getIsLoggedIn(),
      loginDetailsKeeper.isTrialActive(),
      loginDetailsKeeper.isHasActiveSubscription(),
      trialEndedAt,
      subscriptionEnd,
      loginDetailsKeeper.getSubscriptionType()
    );
    File userDataFile = getUserDataFile(userDetailsFileName);
    try {
      String json = MAPPER.writeValueAsString(userData);
      byte[] encrypted = EncryptionUtils.encrypt(json);
      Files.write(userDataFile.toPath(), encrypted);
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
