// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.BrowserStackLoginData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldBuilder;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;

public class BrowserStackLoginStepGenerator extends AbstractStepGenerator {

  public BrowserStackLoginStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return "BrowserStack Login";
  }

  @Override
  protected JPanel createWrapperPanel() {
    BrowserStackLoginData loginData = new BrowserStackLoginData();
    configCollector.setBrowserStackLoginData(loginData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(loginData));
    return contentWrapper;
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    BrowserStackLoginData loginFormData = (BrowserStackLoginData) formData;
    createLoginField(gbc, panel, loginFormData);
    createAccessKeyField(gbc, panel, loginFormData);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, loginFormData, gbc);
    addVerticalStrut(1, gbc, panel);
  }

  private void createLoginField(GridBagConstraints gbc, ExpandUnderneathPanel panel, BrowserStackLoginData loginFormData) {
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.connection.username"), loginFormData.getUsername()).nextRow()
      .withAction(loginFormData::setUsername, mainFieldsRunnableList)
      .build();
  }

  private void createAccessKeyField(GridBagConstraints gbc, ExpandUnderneathPanel panel, BrowserStackLoginData loginFormData) {
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.connection.access.key"), loginFormData.getAccessKey()).nextRow()
      .withAction(loginFormData::setAccessKey, mainFieldsRunnableList)
      .build();
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel) {
    // No specific fields needed
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getDbConfigs().remove(data);
  }

  @Override
  protected JPanel createAddButtonPanel(){
    // No need of creating add button's panel
    return new JPanel();
  }

  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    BrowserStackLoginData loginFormData = (BrowserStackLoginData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        Container contentWrapper = expandedPanelWrapper.getParent();
        contentWrapper.removeAll();
        JPanel collapsedPanel = subPanelBuilder.buildCollapsedSubPanel(loginFormData.getBrowserStackLogin(), loginFormData,  (JPanel)contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  @Override
  public void onDeselectAction() {
    configCollector.setBrowserStackLoginData(null);
  }
}
