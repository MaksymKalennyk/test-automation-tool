// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.searching.SearchingFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.searching.SearchingTool;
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

import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.createCheckboxWithRunnableAction;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;

public class SearchingStepGenerator extends AbstractStepGenerator {

  private final List<Runnable> searchingFieldsRunnableList = new ArrayList<>();

  public SearchingStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return WizardUiBundle.message("generator.searching.label");
  }

  @Override
  protected JPanel createWrapperPanel() {
    SearchingFormData searchingData = new SearchingFormData();
    List<String> existing = ContainerUtil.map(configCollector.getSearchingConfigs(), SearchingFormData::getAlias);
    searchingData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.elastic"), existing));
    configCollector.addSearchingConfig(searchingData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(searchingData));
    return contentWrapper;
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    SearchingFormData searchingFormData = (SearchingFormData)formData;
    CustomWizardButtonsFactory.createTypeButtonsGroup(SearchingTool.class, gbc, panel);
    createFieldWithValidation(WizardUiBundle.message("generator.general.alias"), searchingFormData.getAlias(), searchingFormData::setAlias,
                              searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS);
    createFieldWithValidation(WizardUiBundle.message("generator.connection.host"), searchingFormData.getHost(), searchingFormData::setHost,
                              searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.connection.port"), searchingFormData.getPort(), searchingFormData::setPort,
                              searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
    createFieldWithValidation(WizardUiBundle.message("generator.searching.scheme"), searchingFormData.getSchema(), searchingFormData::setSchema,
                              searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    //createFieldWithValidation(WizardUiBundle.message("generator.searching.connection.timeout"), searchingFormData.getConnectionTimeout(), searchingFormData::setConnectionTimeout,
    //                          searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
    //createFieldWithValidation(WizardUiBundle.message("generator.searching.socket.timeout"), searchingFormData.getSocketTimeout(), searchingFormData::setSocketTimeout,
    //                          searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
    //createFieldWithValidation(WizardUiBundle.message("generator.searching.service.name"), searchingFormData.getServiceName(), searchingFormData::setServiceName,
    //                          searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    //createFieldWithValidation(WizardUiBundle.message("generator.aws.region"), searchingFormData.getRegion(), searchingFormData::setRegion,
    //                          searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.connection.username"), searchingFormData.getUsername(), searchingFormData::setUsername,
                              searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.connection.password"), searchingFormData.getPassword(), searchingFormData::setPassword,
                              searchingFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    addCheckBoxesPanel(gbc, panel, searchingFormData);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, formData, gbc);
    addVerticalStrut(1, gbc, panel);
  }

  private void addCheckBoxesPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, SearchingFormData searchingFormData) {
    GridBagConstraints gbc2 = new GridBagConstraints();
    JPanel checkBoxesPanel = createCheckBoxesPanel(gbc2);
    createEnabledCheckbox(gbc2, checkBoxesPanel, searchingFormData);
    createTruncateCheckbox(gbc2, checkBoxesPanel, searchingFormData);
    createSignerCheckbox(gbc2, checkBoxesPanel, searchingFormData);
    addRow(gbc);
    panel.add(checkBoxesPanel, gbc);
  }

  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    SearchingFormData searchingFormData = (SearchingFormData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        searchingFieldsRunnableList.forEach(Runnable::run);
        Container contentWrapper = expandedPanelWrapper.getParent();
        contentWrapper.removeAll();

        JPanel collapsedPanel = subPanelBuilder.buildCollapsedSubPanel(searchingFormData.getSearchingTool(), searchingFormData, (JPanel)contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  private void createEnabledCheckbox(GridBagConstraints gbc, JPanel panel, SearchingFormData searchingFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.general.enabled"), gbc, panel, mainFieldsRunnableList, searchingFormData::isEnabled, searchingFormData::setEnabled, true);
  }

  private void createTruncateCheckbox(GridBagConstraints gbc, JPanel panel, SearchingFormData searchingFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.storage.truncate"), gbc, panel, mainFieldsRunnableList, searchingFormData::isTruncate, searchingFormData::setTruncate, true);
  }

  private void createSignerCheckbox(GridBagConstraints gbc, JPanel panel, SearchingFormData searchingFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.searching.signer"), gbc, panel, mainFieldsRunnableList, searchingFormData::isSigner, searchingFormData::setSigner, true);
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel) {
    // No type based fields needed
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getSearchingConfigs().remove(data);
  }

  @Override
  public void onDeselectAction() {
    configCollector.getSearchingConfigs().clear();
  }
}
