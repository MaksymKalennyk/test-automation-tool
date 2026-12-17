// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.testingEndpoints.functions.impl;

import com.intellij.icons.AllIcons;
import com.intellij.ide.actions.testingEndpoints.TestingEndpointsRequestSender;
import com.intellij.ide.actions.testingEndpoints.functions.AbstractFunctionPanelCreator;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigDialogUtil;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

public final class UpdateTrialFunctionPanelCreator extends AbstractFunctionPanelCreator {

  private static final String UPDATE_TRIAL_LABEL = "Update Trial for Device";
  private static final String UPDATE_TRIAL_BUTTON = "Update trial";
  private static final String DATE_FORMAT_PATTERN = "yyyy-MM-dd";

  private JSpinner expirationDateSpinner;

  @Override
  public JBPanel<?> createContentPanel() {
    JBPanel<?> formPanel = new JBPanel<>(new GridBagLayout());
    GridBagConstraints gbc = GlobalConfigDialogUtil.createDefaultGridBagConstraints();
    createExpirationDateSpinner(gbc, formPanel);
    addVerticalStrut(gbc, formPanel);
    return formPanel;
  }

  private void createExpirationDateSpinner(GridBagConstraints gbc, JBPanel<?> formPanel) {
    gbc.gridy++;
    LocalDateTime expirationTime = LoginDetailsKeeper.getInstance().getTrialEndedAt();
    if (Objects.isNull(expirationTime)) {
      addExpirationDateErrorLabel(gbc, formPanel);
      return;
    }
    Date currentExpirationTime = Date.from(expirationTime.atZone(ZoneId.systemDefault()).toInstant());
    SpinnerDateModel dateModel = new SpinnerDateModel(currentExpirationTime, null, null, Calendar.DAY_OF_MONTH);
    expirationDateSpinner = new JSpinner(dateModel);
    JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(expirationDateSpinner, DATE_FORMAT_PATTERN);
    expirationDateSpinner.setEditor(dateEditor);
    gbc.gridx = 0;
    formPanel.add(new JLabel("Expiration date"), gbc);
    gbc.gridx = 1;
    formPanel.add(expirationDateSpinner, gbc);
  }

  private void addExpirationDateErrorLabel(GridBagConstraints gbc, JBPanel<?> formPanel) {
    JBLabel errorLabel = new JBLabel("Internal expiration date is null");
    errorLabel.setForeground(JBColor.RED);
    formPanel.add(errorLabel, gbc);
  }

  @Override
  public String getFunctionLabel() {
    return UPDATE_TRIAL_LABEL;
  }

  @Override
  public JBPanel<?> createSouthPanel() {
    JBPanel<?> southPanel = new JBPanel<>();
    JButton updateButton = createRemoveButton();
    southPanel.add(updateButton);
    return southPanel;
  }

  private JButton createRemoveButton() {
    JButton removeButton = new JButton(UPDATE_TRIAL_BUTTON);
    removeButton.addActionListener(e -> {
      int dialogResponse = showConfirmationDialog();
      if (dialogResponse == Messages.OK) {
        TestingEndpointsRequestSender.sendUpdateTrialByClientUuid(
          getLocalDateTimeFromSpinner(expirationDateSpinner)
        );
      }
    });
    return removeButton;
  }

  private static int showConfirmationDialog() {
    return Messages.showOkCancelDialog(
      "Update trial for client?", "Update Trial",
      "OK", "Cancel", AllIcons.General.BalloonInformation);
  }

  private LocalDateTime getLocalDateTimeFromSpinner(JSpinner activationDateSpinner) {
    LocalTime currentTime = LocalTime.now();
    Date activationDate = (Date)activationDateSpinner.getValue();
    return activationDate.toInstant()
      .atZone(ZoneId.systemDefault())
      .toLocalDate()
      .atTime(currentTime);
  }

  private static void addVerticalStrut(final GridBagConstraints gbc, final JBPanel<?> formPanel) {
    gbc.gridy++;
    gbc.gridx = 0;
    formPanel.add(Box.createVerticalStrut(10), gbc);
  }

}
