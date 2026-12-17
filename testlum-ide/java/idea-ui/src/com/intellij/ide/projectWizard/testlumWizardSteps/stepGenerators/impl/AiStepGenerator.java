// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.ai.AiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.ExpandUnderneathPanel;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.createCheckboxWithRunnableAction;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.addRow;

public final class AiStepGenerator extends AbstractStepGenerator {

  public AiStepGenerator(final ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return WizardUiBundle.message("generator.ai.label");
  }

  @Override
  protected JPanel createWrapperPanel() {
    AiFormData aiData = new AiFormData();
    List<String> existingAliases = ContainerUtil.map(configCollector.getAiConfigs(), AiFormData::getAlias);
    aiData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.ai"), existingAliases));
    configCollector.addAiConfig(aiData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(aiData));
    return contentWrapper;
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    AiFormData aiFormData = (AiFormData) formData;
    createFieldWithValidation(WizardUiBundle.message("generator.general.alias"), aiFormData.getAlias(), aiFormData::setAlias,
                              mainFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS);
    createFieldWithValidation(WizardUiBundle.message("generator.ai.apiKey"), aiFormData.getApiKey(), aiFormData::setApiKey,
                              mainFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.ai.modelName"), aiFormData.getModelName(), aiFormData::setModelName,
                              mainFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.ai.baseUrl"), aiFormData.getBaseUrl(), aiFormData::setBaseUrl,
                              mainFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);

    addRow(gbc);

    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.general.enabled"), gbc, panel, mainFieldsRunnableList, aiFormData::isEnabled, aiFormData::setEnabled);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, aiFormData, gbc);
    addVerticalStrut(1, gbc, panel);
  }

  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    AiFormData aiFormData = (AiFormData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        Container contentWrapper = expandedPanelWrapper.getParent();
        contentWrapper.removeAll();
        JPanel collapsedPanel = subPanelBuilder.buildCollapsedSubPanel(aiFormData.getAiTool(), aiFormData, (JPanel)contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel) {
    clearPanelWithRunnableList(specificFieldsPanel, List.of());
    updateComponent(specificFieldsPanel);
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getAiConfigs().remove(data);
  }

  @Override
  public void onDeselectAction() {
    configCollector.getAiConfigs().clear();
  }
}
