// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.DeviceFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.MobileConnectionType;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.MobileFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractUiStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldBuilder;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils.wrapComponentWithFixedHeight;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.WIZARD_FIELD_HEIGHT;

public class MobileBrowserStepGenerator extends AbstractUiStepGenerator {

  private static final String[] connectionTypesList = Arrays.stream(MobileConnectionType.values()).map(MobileConnectionType::getUiLabel).toArray(String[]::new);
  protected List<Runnable> connectionTypeFieldsRunnableList = new ArrayList<>();
  protected List<Runnable> googlePlayFieldsRunnableList = new ArrayList<>();
  protected LabeledComboBox connectionTypeComboBox;
  protected LabeledComboBox platformComboBox;
  protected Runnable dataRemoveAction;
  protected Icon deviceIcon;

  public MobileBrowserStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return "Mobile Browser";
  }

  @Override
  protected JPanel createWrapperPanel() {
    DeviceFormData mobileBrowserData = new DeviceFormData();
    List<String> existing = ContainerUtil.map(configCollector.getMobileBrowserDeviceConfigs(), DeviceFormData::getAlias);
    mobileBrowserData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.mobile.browser"), existing));
    configCollector.addMobileBrowserDeviceConfig(mobileBrowserData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(mobileBrowserData));
    return contentWrapper;
  }

  @Override
  public JPanel buildExpandedContent(FormData data) {
    initFormData((DeviceFormData)data);
    if (commonConfigPanel == null) {
      commonConfigPanel = buildCommonConfigCollapsedPanel();
      expandCommonConfigPanel();
      expandedConfigPanel.add(commonConfigPanel, 0);
    }
    return super.buildExpandedContent(data);
  }

  private void initFormData(DeviceFormData data) {
    if (commonUiFormData == null) {
      commonUiFormData = new MobileFormData();
      configCollector.setMobileBrowserCommonUiFormData((MobileFormData)commonUiFormData);
    }
    dataRemoveAction = () -> configCollector.getMobileBrowserDeviceConfigs().remove(data);
    deviceIcon = AllIcons.Testlum.BigTags.Mobilebrowser;
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    expandedPanelWrapper.putClientProperty(CUSTOM_ERROR_KEY, null);
    DeviceFormData deviceFormData = (DeviceFormData) formData;
    createDeviceLabel(gbc, panel);
    createAliasField(gbc, panel, deviceFormData);
    createPlatformNameComboBox(gbc, panel, deviceFormData);
    createConnectionTypePanel(gbc, panel, deviceFormData);
    createDeviceEnabledCheckBox(gbc, panel, deviceFormData);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, formData, gbc);
    addVerticalStrut(1, gbc, panel);
  }

  private void createConnectionTypePanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, DeviceFormData deviceFormData) {
    GridBagConstraints gbcForSpecificFields = new GridBagConstraints();
    gbcForSpecificFields.gridy = gbc.gridy;
    JPanel specificFieldsPanel = createSpecificFieldsPanel(gbcForSpecificFields);
    fillConnectionTypeFieldsPanel(gbcForSpecificFields, deviceFormData, specificFieldsPanel);
    gbc.gridy += gbcForSpecificFields.gridy;
    panel.add(specificFieldsPanel, gbc);
    if (connectionTypeComboBox != null) {
      connectionTypeComboBox.addActionListener(e -> {
        fillConnectionTypeFieldsPanel(gbcForSpecificFields, deviceFormData, specificFieldsPanel);
      });
    }
    if (platformComboBox != null) {
      platformComboBox.addActionListener(e -> {
        String selectedPlatform = (String) platformComboBox.getSelectedItem();
        deviceFormData.setPlatformName(selectedPlatform);
        fillConnectionTypeFieldsPanel(gbcForSpecificFields, deviceFormData, specificFieldsPanel);
      });
    }
  }

  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    DeviceFormData deviceFormData = (DeviceFormData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        commonFieldsRunnableList.forEach(Runnable::run);
        connectionTypeFieldsRunnableList.forEach(Runnable::run);
        googlePlayFieldsRunnableList.forEach(Runnable::run);
        JPanel contentWrapper = (JPanel)expandedPanelWrapper.getParent();
        contentWrapper.putClientProperty(CUSTOM_ERROR_KEY, null);
        contentWrapper.removeAll();
        JPanel collapsedPanel = buildCollapsedPanel(deviceFormData, contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getMobileBrowserDeviceConfigs().remove(data);
  }

  protected void fillConnectionTypeFieldsPanel(GridBagConstraints gbc, DeviceFormData deviceFormData, JPanel panel) {
    VALIDATOR.removeFieldValidatorsByProperty(PANEL_TYPE_FIELD_KEY, PANEL_TYPE_FIELD_VALUE);
    panel.removeAll();
    String selectedComboBoxType = (String)connectionTypeComboBox.getSelectedItem();
    boolean isAppiumConnection = MobileConnectionType.getEnumByUiLabel(selectedComboBoxType) == MobileConnectionType.APPIUM;
    createDeviceNameField(isAppiumConnection, gbc, panel, deviceFormData);
    createPlatformVersionField(isAppiumConnection, gbc, panel, deviceFormData);
    if (isAppiumConnection) {
      createUdidField(gbc, panel, deviceFormData);
    }
    updateComponent(panel);
  }

  private void updateConnectionTypeSpecificFields(MobileConnectionType connectionType, MobileFormData mobileFormData, JPanel panel, GridBagConstraints gbc) {
    mainFieldsRunnableList.add(() -> mobileFormData.setConnectionType(connectionType));
    VALIDATOR.removeFieldValidatorsByProperty(PANEL_TYPE_FIELD_KEY, "configField");
    panel.removeAll();
    addRow(gbc);
    if (connectionType == MobileConnectionType.APPIUM) {
      createAppiumUrlField(mobileFormData, panel, gbc);
    }
    updateComponent(panel);
  }

  private JPanel buildCollapsedPanel(DeviceFormData data, JPanel contentWrapper) {
    JPanel collapsedPanel = createWizardStepSubPanel();
    createDeviceLabel(collapsedPanel);
    JPanel deleteButtonPanel = subPanelBuilder.createDeleteButtonPanel(contentWrapper, collapsedPanel, dataRemoveAction);
    collapsedPanel.add(deleteButtonPanel, BorderLayout.EAST);
    subPanelBuilder.addClickListenerToExpandPanel(data, contentWrapper, collapsedPanel);
    return collapsedPanel;
  }

  private void createDeviceLabel(GridBagConstraints gbc, ExpandUnderneathPanel panel) {
    JLabel deviceLabel = new JLabel(WizardUiBundle.message("generator.mobile.config"));
    deviceLabel.setFont(GeneralWizardConstants.ARIAL_BOLD_MEDIUM_FONT);
    deviceLabel.setIcon(AllIcons.Testlum.BigTags.Mobilebrowser);
    deviceLabel.setIconTextGap(8);
    gbc.gridy++;
    gbc.insets = new Insets(12, 16, 10, 10);
    panel.add(deviceLabel, gbc);
    gbc.insets = new Insets(8, 10, 10, 10);
  }

  private void createAliasField(GridBagConstraints gbc, ExpandUnderneathPanel panel, DeviceFormData deviceFormData) {
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.general.alias"), deviceFormData.getAlias()).nextRow()
      .withAction(deviceFormData::setAlias, mainFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS)
      .build();
  }

  private void createDeviceEnabledCheckBox(GridBagConstraints gbc, ExpandUnderneathPanel panel, DeviceFormData deviceFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.mobile.device.enabled"), gbc, panel, mainFieldsRunnableList, deviceFormData::isDeviceEnabled, deviceFormData::setDeviceEnabled);
  }

  private void createPlatformNameComboBox(GridBagConstraints gbc, ExpandUnderneathPanel panel, DeviceFormData deviceFormData) {
    platformComboBox = createComboBoxWithRunnableAction(WizardUiBundle.message("generator.mobile.platform"), gbc, panel, new String[]{"android", "ios"}, mainFieldsRunnableList,
                                     deviceFormData.getPlatformName(),
                                     deviceFormData::setPlatformName);
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel) {
    // No need for additional fields
  }

  private void createAppiumUrlField(MobileFormData mobileFormData, JPanel panel, GridBagConstraints gbc) {
    LabeledTextField field = new StepGeneratorFieldBuilder(gbc, panel)
      .create(WizardUiBundle.message("generator.mobile.appium.url"), mobileFormData.getAppiumUrl()).nextRow()
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY, ValidationRule.URL)
      .withClientProperty(PANEL_TYPE_FIELD_KEY, "configField")
      .build();
    addFieldChangeListener(mobileFormData::setAppiumUrl, field);
  }

  private void createDeviceNameField(boolean isAppiumConnection, GridBagConstraints gbc, JPanel panel, DeviceFormData deviceFormData) {
    new StepGeneratorFieldBuilder(gbc, panel)
      .create(WizardUiBundle.message("generator.mobile.device.name"),
              isAppiumConnection ? deviceFormData.getAppiumDeviceName() : deviceFormData.getBrowserStackDeviceName()
      ).nextRow()
      .withAction(isAppiumConnection ? deviceFormData::setAppiumDeviceName : deviceFormData::setBrowserStackDeviceName, connectionTypeFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .withClientProperty(PANEL_TYPE_FIELD_KEY, PANEL_TYPE_FIELD_VALUE)
      .build();
  }

  private void createPlatformVersionField(boolean isAppiumConnection, GridBagConstraints gbc, JPanel panel, DeviceFormData deviceFormData) {
    new StepGeneratorFieldBuilder(gbc, panel)
      .create(WizardUiBundle.message("generator.mobile.platform.version"),
              isAppiumConnection ? deviceFormData.getAppiumPlatformVersion() : deviceFormData.getBrowserStackPlatformVersion()
      ).nextRow()
      .withAction(isAppiumConnection ? deviceFormData::setAppiumPlatformVersion : deviceFormData::setBrowserStackPlatformVersion, connectionTypeFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .withClientProperty(PANEL_TYPE_FIELD_KEY, PANEL_TYPE_FIELD_VALUE)
      .build();
  }

  private void createUdidField(GridBagConstraints gbc, JPanel panel, DeviceFormData deviceFormData) {
    new StepGeneratorFieldBuilder(gbc, panel)
      .create(WizardUiBundle.message("generator.mobile.device.udid"), deviceFormData.getAppiumUdid()).nextRow()
      .withAction(deviceFormData::setAppiumUdid, connectionTypeFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .withClientProperty(PANEL_TYPE_FIELD_KEY, PANEL_TYPE_FIELD_VALUE)
      .build();
  }

  private void createDeviceLabel(JPanel collapsedPanel) {
    JLabel label = new JLabel() {
      @Override
      protected void paintComponent(Graphics g) {
        setForeground(getCompletedFontColor.get());
        super.paintComponent(g);
      }
    };
    String displayText = "Device " + contentWrappers.size();
    label.setText(displayText);
    label.setIcon(deviceIcon);
    label.setIconTextGap(8);
    label.setFont(GeneralWizardConstants.ARIAL_BOLD_MEDIUM_FONT);
    collapsedPanel.add(label, BorderLayout.WEST);
  }

  @Override
  protected void addCommonUiConfigFields(GridBagConstraints gbc, ExpandUnderneathPanel panel) {
    addRow(gbc);
    MobileFormData mobileFormData = (MobileFormData)commonUiFormData;
    connectionTypeComboBox = new LabeledComboBox(WizardUiBundle.message("generator.mobile.connection.type"));
    connectionTypeComboBox.setModel(new DefaultComboBoxModel<>(connectionTypesList));
    if (mobileFormData.getConnectionType() != null) {
      connectionTypeComboBox.setSelectedItem(mobileFormData.getConnectionType().getUiLabel());
    }
    connectionTypeComboBox.addActionListener(e -> {
      ((MobileFormData)commonUiFormData).setConnectionType(
        MobileConnectionType.getEnumByUiLabel((String)connectionTypeComboBox.getSelectedItem()));
      contentWrappers.forEach(wrapper ->
                      wrapper.putClientProperty(CUSTOM_ERROR_KEY, WizardUiBundle.message("error.connection")));
    });
    JPanel mainFieldsPanel = new JPanel();
    mainFieldsPanel.setLayout(new BoxLayout(mainFieldsPanel, BoxLayout.Y_AXIS));
    connectionTypeComboBox.addActionListener(e ->
                                updateConnectionTypeSpecificFields(
                                  MobileConnectionType.getEnumByUiLabel((String)connectionTypeComboBox.getSelectedItem()),
                                  mobileFormData, mainFieldsPanel, gbc));
    panel.add(wrapComponentWithFixedHeight(connectionTypeComboBox, WIZARD_FIELD_HEIGHT), gbc);
    MobileConnectionType connectionType = MobileConnectionType.getEnumByUiLabel((String)connectionTypeComboBox.getSelectedItem());
    updateConnectionTypeSpecificFields(connectionType, mobileFormData, mainFieldsPanel, gbc);
    panel.add(mainFieldsPanel, gbc);
  }

  @Override
  public void onDeselectAction() {
    configCollector.setMobileBrowserCommonUiFormData(null);
    configCollector.getMobileBrowserDeviceConfigs().clear();
  }
}