// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared;

public enum WriteMode {

  STANDARD(false, true, false),
  SILENT_FLUSH(true, false, false),
  PSI_UPDATE_FLUSH(true, true, true);

  private final boolean suppressReparse;
  private final boolean processPendingChange;
  private final boolean updatePsi;

  WriteMode(boolean suppressReparse, boolean processPendingChange, boolean updatePsi) {
    this.suppressReparse = suppressReparse;
    this.processPendingChange = processPendingChange;
    this.updatePsi = updatePsi;
  }

  public boolean isSuppressReparse() {
    return suppressReparse;
  }

  public boolean isProcessPendingChange() {
    return processPendingChange;
  }

  public boolean isUpdatePsi() {
    return updatePsi;
  }
}
