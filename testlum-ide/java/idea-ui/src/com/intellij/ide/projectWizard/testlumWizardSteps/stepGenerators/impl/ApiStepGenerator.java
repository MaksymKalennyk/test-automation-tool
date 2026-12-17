// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.api.*;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.CustomWizardButtonsFactory;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldBuilder;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;

public class ApiStepGenerator extends AbstractStepGenerator {

  private static final String[] authTypesList = Arrays.stream(AuthType.values()).map(AuthType::getUiLabel).toArray(String[]::new);
  private static final String[] protocolsList = Arrays.stream(WebSocketProtocol.values()).map(WebSocketProtocol::getUiLabel).toArray(String[]::new);
  private final List<Runnable> authFieldsRunnableList = new ArrayList<>();
  private final List<Runnable> apiTypeFieldsRunnableList = new ArrayList<>();

  public ApiStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return WizardUiBundle.message("generator.api.label");
  }

  @Override
  protected JPanel createWrapperPanel() {
    ApiFormData apiData = new ApiFormData();
    List<String> existingAliases = ContainerUtil.map(configCollector.getApiConfigs(), ApiFormData::getAlias);
    apiData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.api"), existingAliases));
    configCollector.addApiConfig(apiData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(apiData));
    return contentWrapper;
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    ApiFormData apiFormData = (ApiFormData)formData;
    ButtonGroup buttonsGroup = CustomWizardButtonsFactory.createTypeButtonsGroup(ApiType.class, gbc, panel);
    createEnabledCheckbox(gbc, panel, apiFormData);
    createAliasField(gbc, panel, apiFormData);
    createUrlField(gbc, panel, apiFormData);
    addRow(gbc);
    subPanelBuilder.createTypeSpecificFieldsPanel(apiFormData,
                                                  text -> {
                                                    ApiType newType = ApiType.getEnumByUiLabel(text);
                                                    apiFormData.setApiType(newType);
                                                    updateUrlFieldToDefault(panel, apiFormData, newType);
                                                  },
                                                  text -> ApiType.getEnumByUiLabel(text) == apiFormData.getApiType(),
                                                  buttonsGroup, gbc, panel);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, apiFormData, gbc);
    addVerticalStrut(1, gbc, panel);
  }

  private void updateUrlFieldToDefault(JPanel panel, ApiFormData data, ApiType newType) {
    String newUrl = getDefaultUrl(newType);

    data.setBaseUrl(newUrl);

    JComponent urlComponent = UIUtils.findComponentWithClientProperty(panel, "WizardPanel_fieldType", "base_url");
    if (urlComponent instanceof LabeledTextField urlTextField) {
      urlTextField.setText(newUrl);
    }
  }

  private String getDefaultUrl(ApiType apiType) {
    return switch (apiType) {
      case HTTP -> WizardUiBundle.message("generator.api.base.url");
      case WEBSOCKET -> WizardUiBundle.message("generator.websocket.base.url");
      case GRAPHQL -> WizardUiBundle.message("generator.graphql.base.url");
    };
  }

  private void createEnabledCheckbox(GridBagConstraints gbc, JPanel panel, ApiFormData apiFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.general.enabled"), gbc, panel, mainFieldsRunnableList, apiFormData::isEnabled, apiFormData::setEnabled);
  }

  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    ApiFormData apiFormData = (ApiFormData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        authFieldsRunnableList.forEach(Runnable::run);
        apiTypeFieldsRunnableList.forEach(Runnable::run);
        Container contentWrapper = expandedPanelWrapper.getParent();
        contentWrapper.removeAll();
        JPanel collapsedPanel = subPanelBuilder.buildCollapsedSubPanel(apiFormData.getApiType(), apiFormData, (JPanel)contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  private void createAliasField(GridBagConstraints gbc, ExpandUnderneathPanel panel, ApiFormData apiFormData) {
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.general.alias"), apiFormData.getAlias()).nextRow()
          .withAction(apiFormData::setAlias, mainFieldsRunnableList)
          .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS)
          .build();
  }

  private void createUrlField(GridBagConstraints gbc, ExpandUnderneathPanel panel, ApiFormData apiFormData) {
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.general.url"), apiFormData.getBaseUrl()).nextRow()
      .withClientProperty("WizardPanel_fieldType", "base_url")
      .withAction(apiFormData::setBaseUrl, mainFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY, getUrlValidationRule(apiFormData.getApiType()))
      .build();
  }

  private static ValidationRule getUrlValidationRule(ApiType apiType) {
    return switch (apiType) {
      case HTTP, GRAPHQL -> ValidationRule.URL;
      case WEBSOCKET -> ValidationRule.WEB_SOCKET_URL;
    };
  }

  protected void createApiSpecificFieldsPanel(GridBagConstraints gbc, LabeledComboBox authComboBox, ApiFormData apiFormData, JPanel panel) {
    clearPanelWithRunnableList(panel, apiTypeFieldsRunnableList);
    AuthType type = AuthType.getEnumByUiLabel((String)authComboBox.getSelectedItem());
    if (!type.equals(apiFormData.getAuthType())) {
      apiFormData.setAuthData(new AuthFormData());
    }
    switch (type) {
      case JWT -> {
        createAutoLogoutCheckbox(gbc, panel, apiFormData);
        createTokenNameField(gbc, panel, apiFormData);
      }
      case CUSTOM -> {
        createAutoLogoutCheckbox(gbc, panel, apiFormData);
        createCustomClassNameField(gbc, panel, apiFormData);
      }
      case BASIC -> createAutoLogoutCheckbox(gbc, panel, apiFormData);
    }
  }

  private void createCustomClassNameField(GridBagConstraints gbc, JPanel panel, ApiFormData apiFormData) {
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.api.auth.class"), apiFormData.getAuthData().getAuthCustomClassName()).nextRow()
      .withAction(apiFormData.getAuthData()::setAuthCustomClassName, authFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .build();
  }

  private void createTokenNameField(GridBagConstraints gbc, JPanel panel, ApiFormData apiFormData) {
    String tokenName = apiFormData.getAuthData().getTokenName();
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.api.auth.token"), tokenName == null ? "token" : tokenName).nextRow()
      .withAction(apiFormData.getAuthData()::setTokenName, authFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .build();
  }

  private void createAutoLogoutCheckbox(GridBagConstraints gbc, JPanel panel, ApiFormData apiFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.api.auth.logout"), gbc, panel, authFieldsRunnableList, apiFormData.getAuthData()::isAutoLogout, apiFormData.getAuthData()::setAutoLogout);
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel apiPanel, JPanel mainPanel) {
    ApiFormData apiFormData = (ApiFormData)data;
    clearPanelWithRunnableList(apiPanel, apiTypeFieldsRunnableList);
    ApiType selectedType = apiFormData.getApiType();
    switch (selectedType) {
      case WEBSOCKET -> createWebsocketProtocolField(gbc, apiPanel, apiFormData);
      case HTTP -> createHttpFields(gbc, apiPanel, apiFormData);
    }
    switchUrlFieldValidationRule(mainPanel, selectedType);
    updateComponent(apiPanel);
  }

  private LabeledComboBox createAuthComboBox(GridBagConstraints gbc, JPanel apiPanel, ApiFormData apiFormData) {
    return createComboBoxWithRunnableAction(WizardUiBundle.message("generator.api.auth.type"), gbc, apiPanel, authTypesList, mainFieldsRunnableList,
                                            apiFormData.getAuthType() != null ? apiFormData.getAuthType().getUiLabel() : null,
                                       text -> apiFormData.setAuthType(AuthType.getEnumByUiLabel(text)));
  }

  private void createWebsocketProtocolField(GridBagConstraints gbc, JPanel apiPanel, ApiFormData apiFormData) {
    createComboBoxWithRunnableAction(WizardUiBundle.message("generator.api.websocket.protocol"), gbc, apiPanel, protocolsList, mainFieldsRunnableList,
                                     apiFormData.getAuthType() != null ? apiFormData.getProtocol().getUiLabel() : null,
                                     text -> apiFormData.setProtocol(WebSocketProtocol.getEnumByUiLabel(text)));
  }

  private void createHttpFields(GridBagConstraints gbc, JPanel apiPanel, ApiFormData apiFormData) {
    LabeledComboBox authComboBox = createAuthComboBox(gbc, apiPanel, apiFormData);
    createAuthTypeFields(gbc, apiPanel, authComboBox, apiFormData);
  }

  private void switchUrlFieldValidationRule(JPanel mainPanel, ApiType selectedType) {
    JComponent urlComponent = UIUtils.findComponentWithClientProperty(mainPanel, "WizardPanel_fieldType", "base_url");
    if (urlComponent instanceof LabeledTextField urlTextField) {
      VALIDATOR.enableValidation(urlTextField, false);
      validateField(urlTextField, getUrlValidationRule(selectedType));
    }
  }

  private void createAuthTypeFields(GridBagConstraints gbc, JPanel apiPanel, LabeledComboBox authComboBox, ApiFormData apiFormData) {
    GridBagConstraints gbcSpecificFieldsPanel = new GridBagConstraints();
    gbcSpecificFieldsPanel.gridy = gbc.gridy;
    addRow(gbc);
    JPanel specificFieldsPanel = createSpecificFieldsPanel(gbcSpecificFieldsPanel);
    createApiSpecificFieldsPanel(gbcSpecificFieldsPanel, authComboBox, apiFormData, specificFieldsPanel);
    gbc.gridy += gbcSpecificFieldsPanel.gridy;
    apiPanel.add(specificFieldsPanel, gbc);
    authComboBox.addActionListener(e -> {
      createApiSpecificFieldsPanel(gbcSpecificFieldsPanel, authComboBox, apiFormData, specificFieldsPanel);
      updateComponent(apiPanel);
    });
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getApiConfigs().remove(data);
  }

  @Override
  public void onDeselectAction() {
    configCollector.getApiConfigs().clear();
  }
}
