// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.file;

import com.intellij.openapi.application.PathManager;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;

import static java.io.File.separator;

public class FileUtil {

  public static @NotNull File getUserDataFile(final String userDataFileName) {
    String osName = System.getProperty("os.name").toLowerCase();
    String loginDetailsFilePath;

    if (osName.contains("win")) {
      loginDetailsFilePath = System.getProperty("user.home") + separator + "Testlum" + separator + userDataFileName;
    }
    else {
      loginDetailsFilePath = PathManager.getHomePath() + separator + userDataFileName;
    }

    File encryptedUserDataFile = new File(loginDetailsFilePath);

    try {
      if (!encryptedUserDataFile.exists()) {
        File parent = encryptedUserDataFile.getParentFile();
        if (parent != null && !parent.exists()) {
          parent.mkdirs();
        }
        boolean isFileCreated = encryptedUserDataFile.createNewFile();
        if (!isFileCreated) {
          throw new IOException("Failed to create file: " + loginDetailsFilePath);
        }
      }

      return encryptedUserDataFile;
    }
    catch (IOException e) {
      throw new RuntimeException("Error while creating the file: " + loginDetailsFilePath, e);
    }

  }

}
