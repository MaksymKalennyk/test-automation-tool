// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.file;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.UserData;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.encryption.EncryptionUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.file.FileUtil.getUserDataFile;

public class FileReader {

  private static final ObjectMapper MAPPER = new ObjectMapper();

  public static boolean isLoginDetailsFileEmpty(final String userDetailsFileName) {
    try {
      File userDataFile = getUserDataFile(userDetailsFileName);
      BufferedReader reader = new BufferedReader(new java.io.FileReader(userDataFile, StandardCharsets.UTF_8));
      return reader.readLine() == null;
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public static UserData readLoginDetailsFromFile(final String userDetailsFileName) {
    try {
      File userDataFile = getUserDataFile(userDetailsFileName);
      byte[] encrypted = Files.readAllBytes(userDataFile.toPath());
      String json = EncryptionUtils.decrypt(encrypted);
      return MAPPER.readValue(json, UserData.class);
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

}
