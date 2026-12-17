// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.*;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Handles active project tracking after startup. This class ensures that
 * the currently active project is set and saved.
 * <p>
 * Purpose of saving project - to ensures creation of some necessary folders
 * and files like `.idea` (which we need for some functionalities) that are
 * getting created after *save* action.
 */
public class ProjectStartupHandler implements InitProjectActivity {

  @Override
  public @Nullable Object run(@NotNull Project project, @NotNull Continuation<? super Unit> $completion) {
    ActiveProjectHolder.setActiveProject(project);
    project.save();
    return Unit.INSTANCE;
  }

}
