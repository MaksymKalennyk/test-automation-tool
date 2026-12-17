// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.project.Project;
import com.intellij.util.messages.MessageBusConnection;

public class TerminalCommandExecutionListener implements TerminalCommandExecutionNotifier {

  private final TestlumLogger LOG = TestlumLogger.of(TerminalCommandExecutionListener.class);
  private final Runnable callback;

  private TerminalCommandExecutionListener(Runnable callback) {
    this.callback = callback;
  }

  @Override
  public void runBeforeTerminalCommandExecution() {
    LOG.debug().log("Terminal command execution listener run: runBeforeTerminalCommandExecution");
    callback.run();
  }

  public static void register(Project project, Runnable callback, Disposable parentDisposable) {
    MessageBusConnection connection = project.getMessageBus().connect(parentDisposable);
    connection.subscribe(TOPIC, new TerminalCommandExecutionListener(callback));
  }
}
