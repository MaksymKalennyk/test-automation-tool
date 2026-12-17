// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging.MessagingFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging.MessagingTool;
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
import static com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging.MessagingTool.*;

public class MessagingStepGenerator extends AbstractStepGenerator {

  private final List<Runnable> messagingFieldsRunnableList = new ArrayList<>();

  private final Map<MessagingTool, FieldCreationConsumer<MessagingFormData, GridBagConstraints, JPanel>> fieldCreationMap = Map.of(
    SENDGRID, (messagingFormData, gbc, panel) ->
      createFieldWithValidation(WizardUiBundle.message("generator.messaging.api.key"), messagingFormData.getApiKey(), messagingFormData::setApiKey, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY),
    SES, (messagingFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.aws.region"), messagingFormData.getRegion(), messagingFormData::setRegion, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.aws.endpoint"), messagingFormData.getEndpoint(), messagingFormData::setEndpoint, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.access.key"), messagingFormData.getAccessKeyId(), messagingFormData::setAccessKeyId, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.aws.secret.access.key"), messagingFormData.getSecretAccessKey(), messagingFormData::setSecretAccessKey, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    },
    SMTP, (messagingFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.connection.host"), messagingFormData.getHost(), messagingFormData::setHost, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.port"), messagingFormData.getPort(), messagingFormData::setPort, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.username"), messagingFormData.getUsername(), messagingFormData::setUsername, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.password"), messagingFormData.getPassword(), messagingFormData::setPassword, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    },
    TWILIO, (messagingFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.messaging.twilio.sid"), messagingFormData.getAccountSid(), messagingFormData::setAccountSid, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.messaging.twilio.token"), messagingFormData.getAuthToken(), messagingFormData::setAuthToken, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.messaging.twilio.number"), messagingFormData.getTwilioNumber(), messagingFormData::setTwilioNumber, messagingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    });

  public MessagingStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return WizardUiBundle.message("generator.messaging.label");
  }

  @Override
  protected JPanel createWrapperPanel() {
    MessagingFormData messagingData = new MessagingFormData();
    List<String> existing = ContainerUtil.map(configCollector.getMessagingConfigs(), MessagingFormData::getAlias);
    messagingData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.messaging"), existing));
    configCollector.addMessagingConfig(messagingData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(messagingData));
    return contentWrapper;
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    MessagingFormData messagingFormData = (MessagingFormData)formData;
    ButtonGroup buttonsGroup = CustomWizardButtonsFactory.createTypeButtonsGroup(MessagingTool.class, gbc, panel);
    createAliasField(gbc, panel, messagingFormData);
    subPanelBuilder.createTypeSpecificFieldsPanel(messagingFormData,
                                  text -> (messagingFormData).setMessagingTool(MessagingTool.getEnumByUiLabel(text)),
                                  text -> MessagingTool.getEnumByUiLabel(text) == messagingFormData.getMessagingTool(),
                                  buttonsGroup, gbc, panel);
    createEnabledCheckbox(gbc, panel, messagingFormData);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, formData, gbc);
    addVerticalStrut(1, gbc, panel);
  }


  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    MessagingFormData messagingFormData = (MessagingFormData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        messagingFieldsRunnableList.forEach(Runnable::run);
        Container contentWrapper = expandedPanelWrapper.getParent();
        contentWrapper.removeAll();
        JPanel collapsedPanel = subPanelBuilder.buildCollapsedSubPanel(messagingFormData.getMessagingTool(), messagingFormData, (JPanel)contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  private LabeledTextField createAliasField(GridBagConstraints gbc, ExpandUnderneathPanel panel, MessagingFormData messagingFormData) {
    return new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.general.alias"), messagingFormData.getAlias()).nextRow()
      .withAction(messagingFormData::setAlias, mainFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS)
      .build();
  }

  private void createEnabledCheckbox(GridBagConstraints gbc, JPanel panel, MessagingFormData messagingFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.general.enabled"), gbc, panel, mainFieldsRunnableList, messagingFormData::isEnabled, messagingFormData::setEnabled);
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel) {
    MessagingFormData messagingFormData = (MessagingFormData)data;
    clearPanelWithRunnableList(specificFieldsPanel, messagingFieldsRunnableList);
    addRow(gbc);
    fieldCreationMap.get(messagingFormData.getMessagingTool()).accept(messagingFormData, gbc, specificFieldsPanel);

    MessagingTool messagingTool = messagingFormData.getMessagingTool();
    if (messagingTool == SMTP) {
      GridBagConstraints gbc2 = new GridBagConstraints();
      JPanel checkBoxesPanel = createCheckBoxesPanel(gbc2);
      createCheckboxWithRunnableAction(WizardUiBundle.message("generator.messaging.smtp.auth"), gbc2, checkBoxesPanel, messagingFieldsRunnableList, messagingFormData::isSmtpAuth, messagingFormData::setSmtpAuth, true);
      createCheckboxWithRunnableAction(WizardUiBundle.message("generator.messaging.smtp.tls"), gbc2, checkBoxesPanel, messagingFieldsRunnableList, messagingFormData::isSmtpStarttlsEnable, messagingFormData::setSmtpStarttlsEnable, true);
      addRow(gbc);
      specificFieldsPanel.add(checkBoxesPanel, gbc);
    }
    updateComponent(specificFieldsPanel);
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getMessagingConfigs().remove(data);
  }

  @Override
  public void onDeselectAction() {
    configCollector.getMessagingConfigs().clear();
  }
}
