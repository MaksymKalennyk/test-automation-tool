// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws.AwsFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws.AwsTool;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.CustomWizardButtonsFactory;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.ExpandUnderneathPanel;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws.AwsTool.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;

public class AwsStepGenerator extends AbstractStepGenerator {

  private final List<Runnable> s3SpecificFieldsRunnableList = new ArrayList<>();

  public AwsStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return WizardUiBundle.message("generator.aws.label");
  }

  @Override
  protected JPanel createWrapperPanel() {
    AwsFormData awsData = new AwsFormData();
    List<String> existing = ContainerUtil.map(configCollector.getAwsConfigs(), AwsFormData::getAlias);
    awsData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.aws"), existing));
    configCollector.addAwsConfig(awsData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(awsData));
    return contentWrapper;
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    AwsFormData awsFormData = (AwsFormData) formData;
    ButtonGroup buttonsGroup = CustomWizardButtonsFactory.createTypeButtonsGroup(AwsTool.class, gbc, panel);
    createFieldWithValidation(WizardUiBundle.message("generator.general.alias"), awsFormData.getAlias(), awsFormData::setAlias,
                              mainFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS);
    createFieldWithValidation(WizardUiBundle.message("generator.aws.region"), awsFormData.getRegion(), awsFormData::setRegion,
                              mainFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.aws.endpoint"), awsFormData.getEndpoint(), awsFormData::setEndpoint,
                              mainFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.connection.access.key"), awsFormData.getAccessKeyId(),
                              awsFormData::setAccessKeyId,
                              mainFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.aws.secret.access.key"), awsFormData.getSecretAccessKey(),
                              awsFormData::setSecretAccessKey,
                              mainFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    addRow(gbc);
    subPanelBuilder.createTypeSpecificFieldsPanel(awsFormData,
                                  text -> awsFormData.setAwsTool(AwsTool.getEnumByUiLabel(text)),
                                  text -> AwsTool.getEnumByUiLabel(text) == awsFormData.getAwsTool(),
                                  buttonsGroup, gbc, panel);
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.general.enabled"), gbc, panel, mainFieldsRunnableList, awsFormData::isEnabled, awsFormData::setEnabled);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, awsFormData, gbc);
    addVerticalStrut(1, gbc, panel);
  }

  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    AwsFormData awsFormData = (AwsFormData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        s3SpecificFieldsRunnableList.forEach(Runnable::run);
        Container contentWrapper = expandedPanelWrapper.getParent();
        contentWrapper.removeAll();
        JPanel collapsedPanel = subPanelBuilder.buildCollapsedSubPanel(awsFormData.getAwsTool(), awsFormData, (JPanel)contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel) {
    AwsFormData awsFormData = (AwsFormData)data;
    clearPanelWithRunnableList(specificFieldsPanel, s3SpecificFieldsRunnableList);
    AwsTool awsTool = awsFormData.getAwsTool();
    if (awsTool == S3) {
      createCheckboxWithRunnableAction(WizardUiBundle.message("generator.storage.truncate"), gbc, specificFieldsPanel, s3SpecificFieldsRunnableList, awsFormData::isTruncate, awsFormData::setTruncate);
      addRow(gbc);
    }
    updateComponent(specificFieldsPanel);
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getAwsConfigs().remove(data);
  }

  @Override
  public void onDeselectAction() {
    configCollector.getAwsConfigs().clear();
  }
}
