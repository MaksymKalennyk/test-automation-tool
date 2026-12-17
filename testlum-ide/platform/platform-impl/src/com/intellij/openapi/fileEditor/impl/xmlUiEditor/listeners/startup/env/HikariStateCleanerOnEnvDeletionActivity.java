// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.env;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.hikari.HikariExpandStateService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileDeleteEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class HikariStateCleanerOnEnvDeletionActivity implements ProjectActivity {

  private static final String ENV_PARENT_FOLDER = "config";

  @Override
  public @Nullable Object execute(@NotNull Project project, @NotNull Continuation<? super Unit> continuation) {
    project.getMessageBus().connect(project).subscribe(VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
      @Override
      public void before(@NotNull List<? extends VFileEvent> events) {
        for (VFileEvent event : events) {
          if (event instanceof VFileDeleteEvent && isEnvFolder(event.getFile())) {
            project.getService(HikariExpandStateService.class).clearStateForParticularFolder(event.getFile().getName());
          }
        }
      }
    });
    return Unit.INSTANCE;
  }

  private static boolean isEnvFolder(@Nullable VirtualFile file) {
    if (file == null || !file.isDirectory()) {
      return false;
    }
    VirtualFile parent = file.getParent();
    return parent != null && ENV_PARENT_FOLDER.equals(parent.getName());
  }
}