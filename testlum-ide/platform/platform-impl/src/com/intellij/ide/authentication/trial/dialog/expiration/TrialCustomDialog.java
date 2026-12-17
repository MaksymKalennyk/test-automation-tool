// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.trial.dialog.expiration;

import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;

public class TrialCustomDialog extends CustomEditorDialog {

  private Runnable okAction;
  private Runnable cancelAction;

  public TrialCustomDialog(final String submitButtonText,
                           final String cancelButtonText,
                           final String title,
                           final JPanel dialogContentPanel,
                           final Runnable okAction,
                           final Runnable cancelAction) {
    super(false, true, submitButtonText, cancelButtonText, title, dialogContentPanel);
    this.okAction = okAction;
    this.cancelAction = cancelAction;
  }

  @Override
  protected void doOKAction() {
    if (okAction != null) {
      this.close(OK_EXIT_CODE);
      okAction.run();
    }
    super.doOKAction();
  }

  @Override
  public void doCancelAction() {
    if (cancelAction != null) {
      this.close(OK_EXIT_CODE);
      cancelAction.run();
    }
    super.doCancelAction();
  }

  @Override
  protected JComponent createSouthPanel() {
    super.createSouthPanel();
    JButton okButton = getButton(getOKAction());
    JButton cancelButton = getButton(getCancelAction());
    styleSouthButtons(okButton, cancelButton);
    return composeSouthButtonsPanel(okButton, cancelButton);
  }

  private static void styleSouthButtons(final JButton okButton, final JButton cancelButton) {
    if (okButton != null) {
      okButton.putClientProperty("Button.arc", 20);
    }
    if (cancelButton != null) {
      cancelButton.putClientProperty("Button.arc", 20);
    }
  }

  private static JPanel composeSouthButtonsPanel(final JButton okButton, final JButton cancelButton) {
    JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, JBUI.scale(10), 0));
    buttonsPanel.setOpaque(false);
    if (okButton != null) {
      buttonsPanel.add(okButton);
    }
    if (cancelButton != null) {
      buttonsPanel.add(cancelButton);
    }
    JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    centerPanel.setOpaque(false);
    centerPanel.setBorder(JBUI.Borders.emptyBottom(10));
    centerPanel.add(buttonsPanel);
    return centerPanel;
  }
}
