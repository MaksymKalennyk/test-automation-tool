// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

public class CustomEditorDialog extends OpaqueDialogWrapper {

  private JPanel dialogContentPanel;
  private Supplier<ValidationInfo> validator;
  private final String cancelButtonText;

  public CustomEditorDialog(boolean canBeParent,
                            String submitButtonText,
                            String cancelButtonText,
                            String title,
                            JPanel dialogContentPanel) {
    super(canBeParent);
    this.cancelButtonText = cancelButtonText;
    this.dialogContentPanel = dialogContentPanel;
    initDialogStyle(submitButtonText, cancelButtonText, title);
  }

  public CustomEditorDialog(@Nullable Project project,
                            String submitButtonText,
                            String cancelButtonText,
                            String title,
                            JPanel dialogContentPanel) {
    super(project);
    this.cancelButtonText = cancelButtonText;
    this.dialogContentPanel = dialogContentPanel;

    initDialogStyle(submitButtonText, cancelButtonText, title);
  }

  public CustomEditorDialog(boolean canBeParent,
                            boolean nonModal,
                            String submitButtonText,
                            String cancelButtonText,
                            String title,
                            JPanel dialogContentPanel) {
    super(null, canBeParent, nonModal ? IdeModalityType.MODELESS : IdeModalityType.IDE);
    this.cancelButtonText = cancelButtonText;
    this.dialogContentPanel = dialogContentPanel;
    initDialogStyle(submitButtonText, cancelButtonText, title);
  }

  private void initDialogStyle(String submitButtonText, String cancelButtonText, String title) {
    setOKButtonText(submitButtonText);
    if (cancelButtonText != null) {
      setCancelButtonText(cancelButtonText);
    }
    setTitle(title);
    init();
    pack();
    startTrackingValidation();
  }

  public CustomEditorDialog(@Nullable Project project,
                            String submitButtonText,
                            String cancelButtonText,
                            String title,
                            JPanel dialogContentPanel,
                            Supplier<ValidationInfo> validator) {
    this(project, submitButtonText, cancelButtonText, title, dialogContentPanel);
    this.validator = validator;
  }

  @Override
  protected Action @NotNull [] createActions() {
    if (cancelButtonText == null) {
      return new Action[]{ getOKAction() };
    }
    return super.createActions();
  }

  @Override
  protected @Nullable JComponent createCenterPanel() {
    JPanel roundedPanel = new JPanel(new BorderLayout(5, 5));
    roundedPanel.setOpaque(false);
    roundedPanel.add(dialogContentPanel);
    return roundedPanel;
  }

  @Override
  protected JComponent createSouthPanel() {
    JComponent southPanel = super.createSouthPanel();
    JButton okButton = getButton(getOKAction());
    JButton cancelButton = getButton(getCancelAction());

    if (okButton != null) {
      okButton.putClientProperty("Button.arc", 20);
    }
    if (cancelButton != null) {
      cancelButton.putClientProperty("Button.arc", 20);
    }

    southPanel.setBorder(null);

    JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    centerPanel.setOpaque(false);
    centerPanel.setBorder(JBUI.Borders.emptyTop(10));
    centerPanel.add(southPanel);
    return centerPanel;
  }

  @Override
  protected @Nullable ValidationInfo doValidate() {
    return this.validator != null ? this.validator.get() : null;
  }

  protected JPanel getDialogContentPanel() {
    return dialogContentPanel;
  }

  /*
   * Reason for returning null - not to save dimension between dialog session
   */
  @Override
  protected @Nullable String getDimensionServiceKey() {
    return null;
  }
}
