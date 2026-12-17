// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.trial.action;

import com.intellij.execution.ExecutionListener;
import com.intellij.execution.executors.DefaultRunExecutor;
import com.intellij.execution.process.ProcessHandler;
import com.intellij.execution.runners.ExecutionEnvironment;
import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.ide.authentication.trial.dialog.email.EmailCollectorDialog;
import com.intellij.ide.authentication.trial.dialog.email.EmailCollectorDialogCreator;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.util.concurrency.AppExecutorUtil;
import okhttp3.*;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

public final class ShowEmailCollectorListener implements ExecutionListener {

  public static final String SHOW_EMAIL_COLLECT_DIALOG_PROPERTY_KEY = "testlum.showEmailCollectDialog";
  public static final String EMAIL_SUBMIT_BUTTON = "Submit";
  public static final String EMAIL_DIALOG_TITLE = "Contact form";

  @Override
  public void processTerminated(@NotNull String executorId,
                                @NotNull ExecutionEnvironment env,
                                @NotNull ProcessHandler handler,
                                int exitCode) {
    if (!DefaultRunExecutor.EXECUTOR_ID.equals(executorId)) {
      return;
    }
    boolean needToShowEmailCollector = PropertiesComponent.getInstance()
      .getBoolean(SHOW_EMAIL_COLLECT_DIALOG_PROPERTY_KEY, false);
    if (needToShowEmailCollector && !LoginDetailsKeeper.getInstance().getIsLoggedIn()) {
      showCollectEmailDialog();
    }
    PropertiesComponent.getInstance()
      .setValue(SHOW_EMAIL_COLLECT_DIALOG_PROPERTY_KEY, false);
  }

  private void showCollectEmailDialog() {
    TextFieldValidator validator = new TextFieldValidator(Disposer.newDisposable());
    AppExecutorUtil.getAppScheduledExecutorService().schedule(() -> {
      ApplicationManager.getApplication().invokeLater(() -> {
        EmailCollectorDialog dialog = new EmailCollectorDialog(
          EMAIL_SUBMIT_BUTTON,
          EMAIL_DIALOG_TITLE,
          EmailCollectorDialogCreator.createEmailCollectDialog(validator),
          RequestSender::sendUpdateTrialWithEmail,
          validator
        );
        dialog.show();
      });
    }, 3, TimeUnit.SECONDS);
  }
}
