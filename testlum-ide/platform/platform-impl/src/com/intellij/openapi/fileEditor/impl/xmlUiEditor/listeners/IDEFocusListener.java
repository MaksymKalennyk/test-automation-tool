// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationActivationListener;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.wm.IdeFrame;
import com.intellij.openapi.project.Project;
import com.intellij.util.messages.MessageBusConnection;

public class IDEFocusListener implements ApplicationActivationListener {

  private final TestlumLogger LOG = TestlumLogger.of(IDEFocusListener.class);
  private final Project project;
  private final Runnable callback;

  private IDEFocusListener(Project project, Runnable callback) {
    this.project = project;
    this.callback = callback;
  }

  @Override
  public void applicationDeactivated(IdeFrame ideFrame) {
    LOG.debug().log("IDE focus listener run: applicationDeactivated");
    if (project.equals(ideFrame.getProject())) {
      callback.run();
    } else {
      LOG.error().log("IDE focus listener run: applicationDeactivated, but active project is not equal to project");
    }
  }

  public static void register(Project project, Runnable callback, Disposable parentDisposable) {
    MessageBusConnection connection = ApplicationManager.getApplication().getMessageBus().connect(parentDisposable);
    connection.subscribe(TOPIC, new IDEFocusListener(project, callback));
  }
}
