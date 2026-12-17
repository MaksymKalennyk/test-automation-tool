// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.ide.plugins.PluginManagerCore;
import com.intellij.ide.plugins.IdeaPluginDescriptor;
import com.intellij.openapi.extensions.PluginId;

import java.util.concurrent.CompletableFuture;

public class EnableLombokPluginOnStartupActivity implements ProjectActivity {

  @Override
  public @Nullable Object execute(@NotNull Project project, @NotNull Continuation<? super @NotNull Unit> $completion) {
    return CompletableFuture.runAsync(() -> {
      PluginId lombokPluginId = PluginId.getId("Lombok");
      IdeaPluginDescriptor lombokDescriptor = PluginManagerCore.getPlugin(lombokPluginId);

      if (lombokDescriptor == null || !lombokDescriptor.isEnabled()) {
        ApplicationManager.getApplication().invokeLater(() -> {
          PluginManagerCore.enablePlugin(lombokPluginId);
          System.out.println("✅ Lombok plugin enabled.");
        });
      } else {
        System.out.println("✅ Lombok plugin already enabled.");
      }
    });
  }
}
