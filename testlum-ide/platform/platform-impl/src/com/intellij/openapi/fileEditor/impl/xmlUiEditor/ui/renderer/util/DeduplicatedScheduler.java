// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.util.Disposer;
import com.intellij.util.Alarm;

/**
 *  Simple scheduler that sets up the task execution with {@link #deduplicationWindowsMs} delay.
 *  If new task comes, the previously scheduled task will be canceled.
 *  <p>
 *  Usage: when you need to perform exactly one action on some period of time.
 *  For example, not to update UI on each user's input (with {@link com.intellij.ui.DocumentAdapter})
 *  but only once in X seconds.
 */
public final class DeduplicatedScheduler implements Disposable {

  private final Alarm scheduler;
  private final Long deduplicationWindowsMs;

  public DeduplicatedScheduler(final Long deduplicationWindowsMs) {
    this.deduplicationWindowsMs = deduplicationWindowsMs;
    this.scheduler = new Alarm(Alarm.ThreadToUse.POOLED_THREAD, this);
  }

  public void scheduleTask(final Runnable task) {
    if (scheduler.isDisposed()) {
      task.run();
    }
    scheduler.cancelAllRequests();
    scheduler.addRequest(task, deduplicationWindowsMs);
  }

  @Override
  public void dispose() {
    if (!scheduler.isDisposed()) {
      Disposer.dispose(scheduler);
    }
  }
}
