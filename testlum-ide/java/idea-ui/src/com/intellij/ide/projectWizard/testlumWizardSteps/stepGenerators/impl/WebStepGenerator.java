// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.*;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi.BrowserType;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.CommonUiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi.WebUIFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi.WebUIType;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractUiStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.CustomWizardButtonsFactory;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldBuilder;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.util.TriConsumer;
import com.intellij.util.containers.ContainerUtil;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;

public class WebStepGenerator extends AbstractUiStepGenerator {

  private static final String[] browserTypesList = Arrays.stream(BrowserType.values()).map(BrowserType::getUiLabel).toArray(String[]::new);
  private final List<Runnable> webTypeFieldsRunnableList = new ArrayList<>();
  private final List<Runnable> browserTypeFieldsRunnableList = new ArrayList<>();
  private final Map<BrowserType, TriConsumer<WebUIFormData, GridBagConstraints, JPanel>> browserTypeFieldsMap = Map.of(
    BrowserType.LOCAL, (webFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.web.browser.driver.version"),
                                webFormData.getDriverVersion(), webFormData::setDriverVersion,
                                browserTypeFieldsRunnableList, gbc, panel);
    },
    BrowserType.REMOTE, (webFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.web.browser.version"), webFormData.getBrowserVersion(), webFormData::setBrowserVersion,
                                browserTypeFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.web.browser.remove.url"), webFormData.getRemoteBrowserURL(), webFormData::setRemoteBrowserURL,
                                browserTypeFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.URL);
    },
    BrowserType.DOCKER, (webFormData, gbc, panel) -> {
      createCheckboxWithRunnableAction(WizardUiBundle.message("generator.web.browser.screen.recording"), gbc, panel, browserTypeFieldsRunnableList,
                                       webFormData::isScreenRecordingEnabled, webFormData::setScreenRecordingEnabled);
      createFieldWithValidation(WizardUiBundle.message("generator.web.browser.screen.recording.output"), webFormData.getScreenRecordingOutputFolder(),
                                webFormData::setScreenRecordingOutputFolder,
                                browserTypeFieldsRunnableList, gbc, panel);
      createFieldWithValidation(WizardUiBundle.message("generator.web.browser.version"), webFormData.getBrowserVersion(), webFormData::setBrowserVersion,
                                browserTypeFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createCheckboxWithRunnableAction(WizardUiBundle.message("generator.web.browser.docker.vnc"), gbc, panel, browserTypeFieldsRunnableList,
                                       webFormData::isEnableVNC, webFormData::setEnableVNC);
      createFieldWithValidation(WizardUiBundle.message("generator.web.browser.docker.network"), webFormData.getDockerNetwork(), webFormData::setDockerNetwork,
                                browserTypeFieldsRunnableList, gbc, panel);
    },
    BrowserType.BROWSER_STACK, (webFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.web.browser.version"), webFormData.getBrowserVersion(), webFormData::setBrowserVersion,
                                browserTypeFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.web.browser.stack.os"), webFormData.getOs(), webFormData::setOs,
                                browserTypeFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.web.browser.stack.os.version"), webFormData.getOsVersion(), webFormData::setOsVersion,
                                browserTypeFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    }
  );

  public WebStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return "Web UI";
  }

  @Override
  protected String getAddButtonLabel() {
    return WizardUiBundle.message("buttons.add.browser.label");
  }

  @Override
  protected String getAddButtonTip() {
    return WizardUiBundle.message("buttons.add.browser.tip");
  }

  @Override
  protected String getSaveButtonTip() {
    return WizardUiBundle.message("buttons.save.browser.tip");
  }

  @Override
  protected String getRemoveButtonTip() {
    return WizardUiBundle.message("buttons.delete.browser.tip");
  }

  @Override
  protected JPanel createWrapperPanel() {
    WebUIFormData webUiFormData = new WebUIFormData();
    List<String> existingAliases = ContainerUtil.map(configCollector.getWebUIConfigs(), WebUIFormData::getAlias);
    webUiFormData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.web"), existingAliases));
    configCollector.addWebUIConfig(webUiFormData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(webUiFormData));
    return contentWrapper;
  }

  @Override
  public JPanel buildExpandedContent(FormData data) {
    initFormData();
    if (commonConfigPanel == null) {
      commonConfigPanel = buildCommonConfigCollapsedPanel();
      expandCommonConfigPanel();
      expandedConfigPanel.add(commonConfigPanel, 0);
    }
    return super.buildExpandedContent(data);
  }

  private void initFormData() {
    if (commonUiFormData == null) {
      commonUiFormData = new CommonUiFormData();
      configCollector.setWebCommonUiFormData(commonUiFormData);
    }
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    WebUIFormData webUIFormData = (WebUIFormData)formData;
    ButtonGroup typeSelector = CustomWizardButtonsFactory.createTypeButtonsGroup(WebUIType.class, gbc, panel);
    createAliasField(gbc, panel, webUIFormData);
    //createBrowserWindowSizeField(gbc, panel, webUIFormData);
    subPanelBuilder.createTypeSpecificFieldsPanel(webUIFormData,
                                  text -> webUIFormData.setType(WebUIType.getEnumByUiLabel(text)),
                                  text -> WebUIType.getEnumByUiLabel(text) == webUIFormData.getType(),
                                  typeSelector, gbc, panel);
    //createCheckboxesPanel(gbc, panel, webUIFormData);
    //LabeledComboBox browserType = createBrowserTypeComboBox(gbc, panel, webUIFormData);
    GridBagConstraints gbcForSpecificFields = new GridBagConstraints();
    gbcForSpecificFields.gridy = gbc.gridy;
    //JPanel specificFieldsPanel = createSpecificFieldsPanel(gbcForSpecificFields);
    //fillSpecificFieldPanel(gbc, panel, gbcForSpecificFields, specificFieldsPanel, browserType, webUIFormData);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, formData, gbc);
    addVerticalStrut(1, gbc, panel);
  }

  private void createCheckboxesPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, WebUIFormData webUIFormData) {
    GridBagConstraints gbc2 = new GridBagConstraints();
    JPanel checkBoxesPanel = createCheckBoxesPanel(gbc2);
    createBrowserEnabledCheckbox(gbc2, checkBoxesPanel, webUIFormData);
    createMaximizedBrowserWindowCheckbox(gbc2, checkBoxesPanel, webUIFormData);
    addRow(gbc);
    panel.add(checkBoxesPanel, gbc);
  }

  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    WebUIFormData webUIFormData = (WebUIFormData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        commonFieldsRunnableList.forEach(Runnable::run);
        webTypeFieldsRunnableList.forEach(Runnable::run);
        browserTypeFieldsRunnableList.forEach(Runnable::run);
        Container contentWrapper = expandedPanelWrapper.getParent();
        contentWrapper.removeAll();
        JPanel collapsedPanel = subPanelBuilder.buildCollapsedSubPanel(webUIFormData.getType(), webUIFormData, (JPanel)contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  private void fillSpecificFieldPanel(GridBagConstraints gbc,
                         ExpandUnderneathPanel panel,
                         GridBagConstraints gbcForSpecificFields,
                         JPanel specificFieldsPanel,
                         LabeledComboBox browserType,
                         WebUIFormData webUIFormData) {
    Runnable createBrowserTypeFieldRunnable = () ->
      createBrowserTypeSpecificFields(gbcForSpecificFields, specificFieldsPanel,
                                      BrowserType.getEnumByUiLabel((String)browserType.getSelectedItem()),
                                      webUIFormData);
    createBrowserTypeFieldRunnable.run();
    gbc.gridy += gbcForSpecificFields.gridy;
    panel.add(specificFieldsPanel, gbc);
    browserType.addActionListener(e -> {
      createBrowserTypeFieldRunnable.run();
      updateComponent(panel);
    });
  }

  private @NotNull LabeledComboBox createBrowserTypeComboBox(GridBagConstraints gbc, ExpandUnderneathPanel panel, WebUIFormData webUIFormData) {
    return createComboBoxWithRunnableAction(WizardUiBundle.message("generator.web.browser.type"), gbc, panel, browserTypesList, mainFieldsRunnableList,
                                       webUIFormData.getBrowserType() != null ? webUIFormData.getBrowserType().getUiLabel() : null,
                                       text -> webUIFormData.setBrowserType(BrowserType.getEnumByUiLabel(text)));
  }

  private void createBrowserEnabledCheckbox(GridBagConstraints gbc, JPanel panel, WebUIFormData webUIFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.general.enabled"), gbc, panel, mainFieldsRunnableList, webUIFormData::isBrowserEnabled, webUIFormData::setBrowserEnabled, true);
  }

  private void createMaximizedBrowserWindowCheckbox(GridBagConstraints gbc, JPanel panel, WebUIFormData webUIFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.web.browser.window.size.max"), gbc, panel, mainFieldsRunnableList, webUIFormData::isMaximizedBrowserWindow, webUIFormData::setMaximizedBrowserWindow, true);
  }

  private void createBrowserWindowSizeField(GridBagConstraints gbc, ExpandUnderneathPanel panel, WebUIFormData webUIFormData) {
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.web.browser.window.size"), webUIFormData.getBrowserWindowSize()).nextRow()
      .withAction(webUIFormData::setBrowserWindowSize, mainFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.WINDOW_SIZE)
      .build();
  }

  private void createAliasField(GridBagConstraints gbc, ExpandUnderneathPanel panel, WebUIFormData webUIFormData) {
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.general.alias"), webUIFormData.getAlias()).nextRow()
      .withAction(webUIFormData::setAlias, mainFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS)
      .build();
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel) {
    //WebUIFormData webFormData = (WebUIFormData)data;
    clearPanelWithRunnableList(specificFieldsPanel, webTypeFieldsRunnableList);
    //WebUIType selectedType = webFormData.getType();
    //if (selectedType != WebUIType.SAFARI) {
    //  createCheckboxWithRunnableAction(WizardUiBundle.message("generator.web.browser.headless"), gbc, specificFieldsPanel, webTypeFieldsRunnableList, webFormData::isHeadlessMode, webFormData::setHeadlessMode);
    //}
    updateComponent(specificFieldsPanel);
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getWebUIConfigs().remove(data);
  }

  private void createBrowserTypeSpecificFields(GridBagConstraints gbc, JPanel panel, BrowserType type, WebUIFormData webFormData){
    clearPanelWithRunnableList(panel, browserTypeFieldsRunnableList);
    TriConsumer<WebUIFormData, GridBagConstraints, JPanel> consumer = browserTypeFieldsMap.get(type);
    if (consumer != null) {
      consumer.accept(webFormData, gbc, panel);
    }
    updateComponent(panel);
  }

  @Override
  protected void addCommonUiConfigFields(GridBagConstraints gbc, ExpandUnderneathPanel panel) {
    // No specific panel fields needed
  }

  @Override
  public void onDeselectAction() {
    configCollector.setWebCommonUiFormData(null);
    configCollector.getWebUIConfigs().clear();
  }
}
