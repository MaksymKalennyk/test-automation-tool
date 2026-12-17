// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services;

import com.intellij.openapi.Disposable;
import com.intellij.util.Alarm;
import java.awt.Component;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public final class UpdateScheduler {
  public static final long PARSING_CALL_TIMEOUT_MS = 100L;
  public static final int UPDATE_UI_TIMER_TIMEOUT = 50;

  private final Alarm pooledAlarm;
  private boolean internalDocumentUpdate = false;
  private boolean uiBuilderActive = false;
  private volatile boolean suppressPostIndexUpdate = false;
  /**
   * Set as 'true' before the PSI update to make {@link ReparseContentDocumentListener}
   * update the UI
   */
  private boolean psiUpdate = false;

  public UpdateScheduler(Disposable parentDisposable) {
    this.pooledAlarm = new Alarm(Alarm.ThreadToUse.POOLED_THREAD, parentDisposable);
  }

  public void setUiBuilderActive(boolean active) {
    this.uiBuilderActive = active;
  }

  public boolean isUiBuilderActive() {
    return uiBuilderActive;
  }

  public void setInternalDocumentUpdate(boolean internalUpdate) {
    this.internalDocumentUpdate = internalUpdate;
  }

  public boolean isInternalDocumentUpdate() {
    return internalDocumentUpdate;
  }

  public boolean isPsiUpdate() {
    return psiUpdate;
  }

  public void setPsiUpdate(boolean psiUpdate) {
    this.psiUpdate = psiUpdate;
  }

  public boolean isDisposed() {
    return pooledAlarm.isDisposed();
  }

  public void cancelAll() {
    pooledAlarm.cancelAllRequests();
  }

  public void schedule(Runnable task, long delayMs) {
    if (!pooledAlarm.isDisposed()) {
      pooledAlarm.addRequest(task, delayMs);
    }
  }

  public void addResizeListener(Component innerComponent, Runnable task) {
    innerComponent.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        try {
          if (!pooledAlarm.isDisposed() && !internalDocumentUpdate) {
            pooledAlarm.cancelAllRequests();
            pooledAlarm.addRequest(task, UPDATE_UI_TIMER_TIMEOUT);
          }
        } catch (Exception ex) {
          ex.printStackTrace();
        }
        internalDocumentUpdate = false;
      }
    });
  }

  public void setSuppressPostIndexUpdate(boolean suppress) {
    this.suppressPostIndexUpdate = suppress;
  }
  public boolean isSuppressPostIndexUpdate() {
    return suppressPostIndexUpdate;
  }
}
