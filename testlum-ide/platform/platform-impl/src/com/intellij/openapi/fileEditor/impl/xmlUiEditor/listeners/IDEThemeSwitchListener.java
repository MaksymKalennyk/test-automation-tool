// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.colors.EditorColorsListener;
import com.intellij.openapi.editor.colors.EditorColorsManager;
import com.intellij.openapi.editor.colors.EditorColorsScheme;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.util.messages.MessageBusConnection;
import org.jetbrains.annotations.Nullable;

public class IDEThemeSwitchListener implements EditorColorsListener {

  private final TestlumLogger LOG = TestlumLogger.of(IDEThemeSwitchListener.class);
  private final Project project;
  private final Runnable callback;

  private IDEThemeSwitchListener(Project project, Runnable callback) {
    this.project = project;
    this.callback = callback;
  }

  @Override
  public void globalSchemeChange(@Nullable EditorColorsScheme scheme) {
    LOG.debug().log("IDE theme switch listener run: globalSchemeChange");
    if(ActiveProjectHolder.getActiveProject().equals(project)) {
      callback.run();
    } else {
      LOG.error().log("IDE theme switch listener run: globalSchemeChange, but active project is not equal to project");
    }
  }

  public static void register(Project project, Runnable callback, Disposable parentDisposable) {
    MessageBusConnection connection = ApplicationManager.getApplication().getMessageBus().connect(parentDisposable);
    connection.subscribe(EditorColorsManager.TOPIC, new IDEThemeSwitchListener(project, callback));
  }
}
