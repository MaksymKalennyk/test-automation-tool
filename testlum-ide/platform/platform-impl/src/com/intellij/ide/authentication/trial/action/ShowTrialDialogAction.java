// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.trial.action;

import com.intellij.ide.authentication.trial.dialog.expiration.TrialCustomDialog;
import com.intellij.ide.authentication.trial.dialog.start.TrialStartedDialogCreator;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import com.intellij.openapi.startup.StartupManager;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ShowTrialDialogAction implements ProjectActivity {

  public static final String TRIAL_ACTIVATED_KEY = "testlum.trialActivatedDialog";
  private static final String TRIAL_DIALOG_SUBMIT_TEXT = "Continue testing";
  private static final String FREE_TRIAL_STARTED_TITLE = "Free trial started";

  @Override
  public @Nullable Object execute(@NotNull Project project, @NotNull Continuation<? super @NotNull Unit> $completion) {
    StartupManager.getInstance(project).runAfterOpened(() -> {
      ApplicationManager.getApplication().invokeLater(() -> {
        boolean isTrialAvailable = PropertiesComponent.getInstance().getBoolean(TRIAL_ACTIVATED_KEY, false);
        System.out.println("show trial dialog?: (from properties): " + isTrialAvailable);
        if (isTrialAvailable && shouldActiveTrialBeShown()) {
          PropertiesComponent.getInstance().unsetValue(TRIAL_ACTIVATED_KEY);
          createAndShowTrialStartedDialog();
        }
      });
    });
    return Unit.INSTANCE;
  }

  private static boolean shouldActiveTrialBeShown() {
    return !LoginDetailsKeeper.getInstance().isHasActiveSubscription() && LoginDetailsKeeper.getInstance().isTrialActive();
  }

  private static void createAndShowTrialStartedDialog() {
    PropertiesComponent.getInstance().setValue(
      ShowEmailCollectorListener.SHOW_EMAIL_COLLECT_DIALOG_PROPERTY_KEY, true);
    ApplicationManager.getApplication().invokeLater(() -> {
      TrialCustomDialog dialog = new TrialCustomDialog(
        TRIAL_DIALOG_SUBMIT_TEXT,
        null,
        FREE_TRIAL_STARTED_TITLE,
        TrialStartedDialogCreator.createTrialDialog(),
        null, null);
      dialog.setModal(false);
      dialog.show();
    }, ModalityState.NON_MODAL);
  }
}
