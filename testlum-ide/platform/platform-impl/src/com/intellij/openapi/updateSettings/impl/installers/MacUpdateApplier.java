// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.updateSettings.impl.installers;

import com.intellij.ide.IdeBundle;
import com.intellij.notification.Notification;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;
import com.intellij.openapi.updateSettings.impl.core.InstallRequest;
import com.intellij.openapi.updateSettings.impl.core.UpdateApplier;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class MacUpdateApplier implements UpdateApplier {

  @Override
  public void install(@NotNull InstallRequest installRequest) throws Exception {
    Notifications.Bus.notify(new Notification(
      IdeBundle.message("updates.notify.group"),
      IdeBundle.message("updates.notify.installing.title"),
      IdeBundle.message("updates.notify.installing.text"),
      NotificationType.INFORMATION
    ));

    Path tempScript = Files.createTempFile("update_and_replace", ".sh");
    Files.copy(installRequest.helperScriptOrBinary(), tempScript, StandardCopyOption.REPLACE_EXISTING);
    tempScript.toFile().setExecutable(true);

    String prompt = installRequest.promptText().replace("\"", "\\\"");
    String appleScript = String.format(
      "do shell script \"\\\"%s\\\" '%s' '%s'\" with administrator privileges with prompt \"%s\"",
      "/private" + tempScript.toAbsolutePath(),
      "/private" + installRequest.artifact().toAbsolutePath(),
      installRequest.appDir(),
      prompt
    );

    Process process = new ProcessBuilder("osascript", "-e", appleScript)
      .redirectErrorStream(true)
      .start();

    int exit = process.waitFor();
    if (exit != 0){
      throw new IOException("Update script failed with code " + exit);
    }
  }
}

