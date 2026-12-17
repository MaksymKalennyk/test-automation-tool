// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.notify;

import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;

import javax.swing.*;

public final class SseReconnectDialog extends CustomEditorDialog {

  private final Runnable continueEvent;
  private final Runnable cancelEvent;

  public SseReconnectDialog(JPanel dialogContentPanel, Runnable continueEvent, Runnable cancelEvent) {
    super(false, true, "Continue", "Cancel", "Active session found", dialogContentPanel);
    this.continueEvent = continueEvent;
    this.cancelEvent = cancelEvent;
  }

  @Override
  protected void doOKAction() {
    if (continueEvent != null) {
      this.close(OK_EXIT_CODE);
      continueEvent.run();
    }
    super.doOKAction();
  }

  @Override
  public void doCancelAction() {
    if (cancelEvent != null) {
      this.close(OK_EXIT_CODE);
      cancelEvent.run();
    }
    super.doCancelAction();
  }
}
