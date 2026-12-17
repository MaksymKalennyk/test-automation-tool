// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.DeviceFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.MobileConnectionType;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.MobileFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.nativeDevice.NativeDeviceFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldBuilder;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.util.containers.ContainerUtil;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.PANEL_TYPE_FIELD_KEY;
import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.PANEL_TYPE_FIELD_VALUE;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.addCheckBoxWithAlignment;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.createCheckboxWithRunnableAction;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;

public class NativeDeviceStepGenerator extends MobileBrowserStepGenerator {

  private final String APP_TYPE_FIELD_VALUE = "typedAppField";
  private final String GOOGLE_TYPE_FIELD_VALUE = "typedGoogleField";

  public NativeDeviceStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return "Native";
  }

  @Override
  protected JPanel createWrapperPanel() {
    NativeDeviceFormData nativeDeviceData = new NativeDeviceFormData();
    java.util.List<String> existing = ContainerUtil.map(configCollector.getNativeDeviceConfigs(), NativeDeviceFormData::getAlias);
    nativeDeviceData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.native"), existing));
    configCollector.addNativeDeviceConfig(nativeDeviceData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(nativeDeviceData));
    return contentWrapper;
  }

  @Override
  public JPanel buildExpandedContent(FormData data) {
    initFormData(data);
    if (commonConfigPanel == null) {
      commonConfigPanel = buildCommonConfigCollapsedPanel();
      expandCommonConfigPanel();
      expandedConfigPanel.add(commonConfigPanel, 0);
    }
    return super.buildExpandedContent(data);
  }

  private void initFormData(FormData data) {
    if (commonUiFormData == null) {
      commonUiFormData = new MobileFormData();
      configCollector.setNativeCommonUiFormData((MobileFormData)commonUiFormData);
    }
    dataRemoveAction = () -> configCollector.getNativeDeviceConfigs().remove(data);
    deviceIcon = AllIcons.Testlum.BigTags.Native;
  }

  @Override
  protected void fillConnectionTypeFieldsPanel(GridBagConstraints gbc, DeviceFormData deviceFormData, JPanel panel) {
    NativeDeviceFormData nativeDeviceData = (NativeDeviceFormData)deviceFormData;
    super.fillConnectionTypeFieldsPanel(gbc, nativeDeviceData, panel);
    String selectedComboBoxType = (String)connectionTypeComboBox.getSelectedItem();
    boolean isAppiumConnection = MobileConnectionType.getEnumByUiLabel(selectedComboBoxType) == MobileConnectionType.APPIUM;
    if (isAppiumConnection) {
      createAppiumConnectionPanel(gbc, panel, nativeDeviceData);
    } else {
      createBrowserStackPanel(gbc, panel, nativeDeviceData);
    }
  }

  private void createAppiumConnectionPanel(GridBagConstraints gbc, JPanel panel, NativeDeviceFormData nativeDeviceData) {
    GridBagConstraints gbc2 = new GridBagConstraints();
    cleanPanelSpecificValidation();
    JPanel appPanel = createSpecificFieldsPanel(gbc2);
    gbc2.gridy = gbc.gridy;
    JCheckBox selectionModeCheckBox = createAppSelectionModeCheckBox(gbc, panel, nativeDeviceData, appPanel, gbc2);
    addRow(gbc);
    createAppFields(selectionModeCheckBox.isSelected(), nativeDeviceData, appPanel, gbc2);
    panel.add(appPanel, gbc);
  }

  private void createBrowserStackPanel(GridBagConstraints gbc, JPanel panel, NativeDeviceFormData nativeDeviceData) {
    cleanPanelSpecificValidation();
    createNativeAppField(nativeDeviceData, panel, gbc);
    GridBagConstraints gbc2 = new GridBagConstraints();
    JPanel googlePlayPanel = createSpecificFieldsPanel(gbc2);
    gbc2.gridy = gbc.gridy;
    JCheckBox googlePlaySelectedCheckbox = createGooglePlayCredentialsPanel(gbc, panel, nativeDeviceData, googlePlayPanel, gbc2);
    addCheckBoxWithAlignment(googlePlaySelectedCheckbox, panel, gbc);
    if (googlePlaySelectedCheckbox.isSelected()) {
      createGoogleFieldsPanel(gbc, panel, nativeDeviceData, googlePlayPanel, gbc2, googlePlaySelectedCheckbox);
    }
  }

  private void cleanPanelSpecificValidation() {
    VALIDATOR.removeFieldValidatorsByProperty(PANEL_TYPE_FIELD_KEY, PANEL_TYPE_FIELD_VALUE);
    VALIDATOR.removeFieldValidatorsByProperty(PANEL_TYPE_FIELD_KEY, APP_TYPE_FIELD_VALUE);
    VALIDATOR.removeFieldValidatorsByProperty(PANEL_TYPE_FIELD_KEY, GOOGLE_TYPE_FIELD_VALUE);
  }

  private @NotNull JCheckBox createGooglePlayCredentialsPanel(GridBagConstraints gbc,
                                                              JPanel panel,
                                                              NativeDeviceFormData nativeDeviceData,
                                                              JPanel googlePlayPanel,
                                                              GridBagConstraints gbc2) {
    JCheckBox googlePlaySelectedCheckbox = createCheckboxWithRunnableAction(WizardUiBundle.message("generator.native.google"), gbc, panel, mainFieldsRunnableList,
                                                                            nativeDeviceData::isGooglePlaySelected, nativeDeviceData::setGooglePlaySelected);
    googlePlaySelectedCheckbox.addActionListener(e -> createGoogleFieldsPanel(gbc, panel, nativeDeviceData, googlePlayPanel, gbc2, googlePlaySelectedCheckbox));
    return googlePlaySelectedCheckbox;
  }

  private void createGoogleFieldsPanel(GridBagConstraints gbc,
                         JPanel panel,
                         NativeDeviceFormData nativeDeviceData,
                         JPanel googlePlayPanel,
                         GridBagConstraints gbc2,
                         JCheckBox googlePlaySelectedCheckbox) {
    if (googlePlaySelectedCheckbox.isSelected()) {
      addRow(gbc);
      panel.add(googlePlayPanel, gbc);
    } else {
      removeRow(gbc);
      panel.remove(googlePlayPanel);
    }
    createGooglePlayFields(googlePlaySelectedCheckbox.isSelected(), nativeDeviceData, googlePlayPanel, gbc2);
    updateComponent(panel);
  }

  private JCheckBox createAppSelectionModeCheckBox(GridBagConstraints gbc,
                         JPanel panel,
                         NativeDeviceFormData nativeDeviceData,
                         JPanel appPanel,
                         GridBagConstraints gbc2) {
    JCheckBox selectionModeCheckBox = createCheckboxWithRunnableAction(WizardUiBundle.message("generator.native.app.selection"), gbc, panel, mainFieldsRunnableList,
                                                                       nativeDeviceData::isAppPackageSelected, nativeDeviceData::setAppPackageSelected);
    selectionModeCheckBox.setToolTipText(WizardUiBundle.message("generator.native.app.selection.tip"));
    selectionModeCheckBox.addActionListener(e -> createAppFields(selectionModeCheckBox.isSelected(), nativeDeviceData, appPanel, gbc2));
    return selectionModeCheckBox;
  }

  private JPanel createAppFields(boolean appPackageSelected, NativeDeviceFormData nativeDeviceData, JPanel appPanel, GridBagConstraints gbc2) {
    VALIDATOR.removeValidatorsFromPanelsFields(appPanel);
    VALIDATOR.removeFieldValidatorsByProperty(PANEL_TYPE_FIELD_KEY, APP_TYPE_FIELD_VALUE);
    appPanel.removeAll();
    gbc2.gridx = 0;
    gbc2.gridy = 0;
    if (appPackageSelected) {
      createNativeAppPackageField(nativeDeviceData, appPanel, gbc2);
      createNativeAppActivityField(nativeDeviceData, appPanel, gbc2);
    } else {
      createNativeAppField(nativeDeviceData, appPanel, gbc2);
    }
    updateComponent(appPanel);
    return appPanel;
  }

  private void createGooglePlayFields(boolean googlePlaySelected, NativeDeviceFormData nativeDeviceData, JPanel googlePlayPanel, GridBagConstraints gbc2) {
    VALIDATOR.removeValidatorsFromPanelsFields(googlePlayPanel);
    VALIDATOR.removeFieldValidatorsByProperty(PANEL_TYPE_FIELD_KEY, GOOGLE_TYPE_FIELD_VALUE);
    googlePlayPanel.removeAll();
    googlePlayFieldsRunnableList.clear();
    gbc2.gridx = 0;
    gbc2.gridy = 0;
    if (googlePlaySelected) {
      createGoogleEmailField(nativeDeviceData, googlePlayPanel, gbc2);
      createGooglePasswordField(nativeDeviceData, googlePlayPanel, gbc2);
    }
    updateComponent(googlePlayPanel);
  }

  private void createNativeAppPackageField(NativeDeviceFormData nativeDeviceData, JPanel appPanel, GridBagConstraints gbc2) {
    new StepGeneratorFieldBuilder(gbc2, appPanel)
      .create(WizardUiBundle.message("generator.native.app.package"), nativeDeviceData.getAppPackage()).nextRow()
      .withAction(nativeDeviceData::setAppPackage, connectionTypeFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .withClientProperty(PANEL_TYPE_FIELD_KEY, APP_TYPE_FIELD_VALUE)
      .build();
  }

  private void createNativeAppActivityField(NativeDeviceFormData nativeDeviceData, JPanel appPanel, GridBagConstraints gbc2) {
    new StepGeneratorFieldBuilder(gbc2, appPanel)
      .create(WizardUiBundle.message("generator.native.app.activity"), nativeDeviceData.getAppActivity()).nextRow()
      .withAction(nativeDeviceData::setAppActivity, connectionTypeFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .withClientProperty(PANEL_TYPE_FIELD_KEY, APP_TYPE_FIELD_VALUE)
      .build();
  }

  private void createNativeAppField(NativeDeviceFormData nativeDeviceData, JPanel appPanel, GridBagConstraints gbc2) {
    new StepGeneratorFieldBuilder(gbc2, appPanel)
      .create(WizardUiBundle.message("generator.native.app"), nativeDeviceData.getApp()).nextRow()
      .withAction(nativeDeviceData::setApp, connectionTypeFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .withClientProperty(PANEL_TYPE_FIELD_KEY, APP_TYPE_FIELD_VALUE)
      .build();
  }

  private void createGoogleEmailField(NativeDeviceFormData nativeDeviceData, JPanel googlePlayPanel, GridBagConstraints gbc2) {
    new StepGeneratorFieldBuilder(gbc2, googlePlayPanel)
      .create(WizardUiBundle.message("generator.native.google.email"), nativeDeviceData.getGooglePlayEmail()).nextRow()
      .withAction(nativeDeviceData::setGooglePlayEmail, connectionTypeFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .withClientProperty(PANEL_TYPE_FIELD_KEY, GOOGLE_TYPE_FIELD_VALUE)
      .build();
  }

  private void createGooglePasswordField(NativeDeviceFormData nativeDeviceData, JPanel googlePlayPanel, GridBagConstraints gbc2) {
    new StepGeneratorFieldBuilder(gbc2, googlePlayPanel)
      .create(WizardUiBundle.message("generator.native.google.password"), nativeDeviceData.getGooglePlayPassword()).nextRow()
      .withAction(nativeDeviceData::setGooglePlayPassword, connectionTypeFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY)
      .withClientProperty(PANEL_TYPE_FIELD_KEY, GOOGLE_TYPE_FIELD_VALUE)
      .build();
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getNativeDeviceConfigs().remove(data);
  }

  @Override
  public void onDeselectAction() {
    configCollector.setNativeCommonUiFormData(null);
    configCollector.getNativeDeviceConfigs().clear();
  }
}
