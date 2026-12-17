// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.util.Alarm;

@Service(Service.Level.PROJECT)
public final class XmlValidationScheduler {

  public static final long VALIDATION_CALL_TIMEOUT_MS = 500L;
  private final Alarm validationAlarm;

  public static XmlValidationScheduler getInstance() {
    return ActiveProjectHolder.getActiveProject().getService(XmlValidationScheduler.class);
  }

  public XmlValidationScheduler() {
    validationAlarm = new Alarm(Alarm.ThreadToUse.SWING_THREAD, null);
  }

  public void schedule(Runnable task, long delayMs) {
    if (!validationAlarm.isDisposed()) {
      validationAlarm.addRequest(task, delayMs);
    }
  }

  public void cancelAll() {
    validationAlarm.cancelAllRequests();
  }

  public boolean isDisposed() {
    return validationAlarm.isDisposed();
  }
}
