// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.trial.dialog.start;

import com.intellij.icons.AllIcons;
import com.intellij.ide.authentication.trial.dialog.DialogUtil;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;

import javax.swing.Box;

public final class TrialStartedDialogCreator {

  private static final String DIALOG_TITLE = "Your free trial has started!";
  private static final String DIALOG_SUBTITLE = "Your trial is active. You have 29 days left.";

  public static JBPanel<?> createTrialDialog() {
    JBPanel<?> contentPanel = DialogUtil.createPanelWithIcon(
      AllIcons.Testlum.Icons.Start_trial_dialog_icon, DIALOG_TITLE);
    JBLabel subtitle = DialogUtil.createSubtitle(DIALOG_SUBTITLE);
    contentPanel.add(Box.createVerticalStrut(JBUI.scale(25)));
    contentPanel.add(subtitle);
    return DialogUtil.createInfoDialogRootPanel(contentPanel);
  }
}
