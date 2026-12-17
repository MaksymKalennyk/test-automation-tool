// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue.QueueFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue.QueueTool;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.CustomWizardButtonsFactory;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldBuilder;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.ide.projectWizard.testlumWizardSteps.utils.FieldCreationConsumer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.ExpandUnderneathPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.createCheckboxWithRunnableAction;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue.QueueTool.*;

public class QueueStepGenerator extends AbstractStepGenerator {

  private List<Runnable> queueFieldsRunnableList = new ArrayList<>();

  private final Map<QueueTool, FieldCreationConsumer<QueueFormData, GridBagConstraints, JPanel>> fieldCreationMap = Map.of(
    KAFKA, (queueFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.queue.kafka.bootstrap"), queueFormData.getBootstrapAddress(), queueFormData::setBootstrapAddress,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.queue.kafka.offset.reset"), queueFormData.getAutoOffsetReset(), queueFormData::setAutoOffsetReset,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      //createFieldWithValidation(WizardUiBundle.message("generator.queue.kafka.max.pool.records"), queueFormData.getMaxPollRecords(), queueFormData::setMaxPollRecords,
      //                          queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
      //createFieldWithValidation(WizardUiBundle.message("generator.queue.kafka.max.pool.interval"), queueFormData.getMaxPollIntervalMs(), queueFormData::setMaxPollIntervalMs,
      //                          queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
      createFieldWithValidation(WizardUiBundle.message("generator.queue.kafka.client.id"), queueFormData.getClientId(), queueFormData::setClientId,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.queue.kafka.group.id"), queueFormData.getGroupId(), queueFormData::setGroupId,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.queue.kafka.commit.timeout"), queueFormData.getAutoCommitTimeout(), queueFormData::setAutoCommitTimeout,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.GREATER_THAN_ZERO_NUMBER);
    },
    RABBITMQ, (queueFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.connection.host"), queueFormData.getHost(), queueFormData::setHost,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.port"), queueFormData.getPort(), queueFormData::setPort,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.username"), queueFormData.getUsername(), queueFormData::setUsername,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.password"), queueFormData.getPassword(), queueFormData::setPassword,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.queue.rabbit.api.port"), queueFormData.getApiPort(), queueFormData::setApiPort,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
      createFieldWithValidation(WizardUiBundle.message("generator.queue.rabbit.virtual.host"), queueFormData.getVirtualHost(), queueFormData::setVirtualHost,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    },
    SQS, (queueFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.aws.region"), queueFormData.getRegion(), queueFormData::setRegion,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.aws.endpoint"), queueFormData.getEndpoint(), queueFormData::setEndpoint,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.access.key"), queueFormData.getAccessKeyId(), queueFormData::setAccessKeyId,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.aws.secret.access.key"), queueFormData.getSecretAccessKey(), queueFormData::setSecretAccessKey,
                                queueFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    });

  public QueueStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return WizardUiBundle.message("generator.queue.label");
  }

  @Override
  protected JPanel createWrapperPanel() {
    QueueFormData queueFormData = new QueueFormData();
    List<String> existing = ContainerUtil.map(configCollector.getQueueConfigs(), QueueFormData::getAlias);
    queueFormData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.queue"), existing));
    configCollector.addQueueConfig(queueFormData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(queueFormData));
    return contentWrapper;
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    QueueFormData queueFormData = (QueueFormData)formData;
    ButtonGroup buttonsGroup = CustomWizardButtonsFactory.createTypeButtonsGroup(QueueTool.class, gbc, panel);
    createAliasField(gbc, panel, queueFormData);
    addRow(gbc);
    subPanelBuilder.createTypeSpecificFieldsPanel(queueFormData,
                                  text -> queueFormData.setQueueTool(QueueTool.getEnumByUiLabel(text)),
                                  text -> QueueTool.getEnumByUiLabel(text) == queueFormData.getQueueTool(),
                                  buttonsGroup, gbc, panel);
    GridBagConstraints gbc2 = new GridBagConstraints();
    JPanel checkBoxesPanel = createCheckBoxesPanel(gbc2);
    createEnabledCheckbox(gbc2, checkBoxesPanel, queueFormData);
    createTruncateCheckbox(gbc2, checkBoxesPanel, queueFormData);
    addRow(gbc);
    panel.add(checkBoxesPanel, gbc);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, formData, gbc);
    addVerticalStrut(1, gbc, panel);
  }


  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    QueueFormData queueFormData = (QueueFormData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        queueFieldsRunnableList.forEach(Runnable::run);
        Container contentWrapper = expandedPanelWrapper.getParent();
        contentWrapper.removeAll();
        JPanel collapsedPanel = subPanelBuilder.buildCollapsedSubPanel(queueFormData.getQueueTool(), queueFormData, (JPanel)contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  private LabeledTextField createAliasField(GridBagConstraints gbc, ExpandUnderneathPanel panel, QueueFormData queueFormData) {
    return new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.general.alias"), queueFormData.getAlias()).nextRow()
      .withAction(queueFormData::setAlias, mainFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS)
      .build();
  }

  private void createEnabledCheckbox(GridBagConstraints gbc, JPanel panel, QueueFormData queueFormData) {
    gbc.gridx++;
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.general.enabled"), gbc, panel, mainFieldsRunnableList, queueFormData::isEnabled, queueFormData::setEnabled);
    gbc.gridy--;
  }

  private void createTruncateCheckbox(GridBagConstraints gbc, JPanel panel, QueueFormData queueFormData) {
    gbc.gridx++;
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.storage.truncate"), gbc, panel, mainFieldsRunnableList, queueFormData::isTruncate, queueFormData::setTruncate);
    gbc.gridy--;
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel) {
    QueueFormData queueFormData = (QueueFormData)data;
    clearPanelWithRunnableList(specificFieldsPanel, queueFieldsRunnableList);
    fieldCreationMap.get(queueFormData.getQueueTool()).accept(queueFormData, gbc, specificFieldsPanel);
    QueueTool queueTool = queueFormData.getQueueTool();
    if (queueTool == RABBITMQ) {
      createCheckboxWithRunnableAction(WizardUiBundle.message("generator.queue.rabbit.metrics"), gbc, specificFieldsPanel, queueFieldsRunnableList, queueFormData::isEnabledMetrics, queueFormData::setEnabledMetrics);
    }
    updateComponent(specificFieldsPanel);
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getQueueConfigs().remove(data);
  }

  @Override
  public void onDeselectAction() {
    configCollector.getQueueConfigs().clear();
  }
}
