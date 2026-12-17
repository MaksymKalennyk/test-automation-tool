// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners;

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupManager;
import com.intellij.openapi.util.Disposer;
import com.intellij.util.messages.MessageBusConnection;

/**
 * Provides a convenient way to execute a callback
 * once a project is fully initialized and ready for PSI-dependent operations.
 * <p>
 * It waits for:
 * <ol>
 *   <li>The project to exit <strong>dumb mode</strong> (i.e. indexing to complete).</li>
 *   <li>The first successful <strong>highlighting pass</strong> (i.e. the daemon finishes running).</li>
 * </ol>
 * Only after both conditions are satisfied, the provided callback is invoked.
 */
public class ProjectPostIndexingListener implements Disposable {

  private MessageBusConnection busConnection;
  private final Runnable onReady;

  public ProjectPostIndexingListener(Project project, Runnable onReady, Disposable parentDisposable) {
    this.onReady = onReady;
    if (Disposer.isDisposed(parentDisposable)) {
      return;
    }
    Disposer.register(parentDisposable, this);
    this.busConnection = project.getMessageBus().connect(this);
    DumbService.getInstance(project).runWhenSmart(() -> {
      if (Disposer.isDisposed(this)) {
        return;
      }
      waitForFirstDaemonFinish();
    });
  }

  private void waitForFirstDaemonFinish() {
    if (busConnection == null) {
      return;
    }
    busConnection.subscribe(DaemonCodeAnalyzer.DAEMON_EVENT_TOPIC, new DaemonCodeAnalyzer.DaemonListener() {
      @Override
      public void daemonFinished() {
        busConnection.disconnect();
        if (!Disposer.isDisposed(ProjectPostIndexingListener.this)) {
          onReady.run();
        }
      }
    });
  }

  @Override
  public void dispose() {
    if (busConnection != null) {
      busConnection.disconnect();
    }
  }
}