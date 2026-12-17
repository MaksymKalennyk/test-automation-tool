// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.CommonUiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl.NativeDeviceStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl.WebStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldBuilder;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.ExpandUnderneathPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.createCheckboxWithRunnableAction;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;

public abstract class AbstractUiStepGenerator extends AbstractStepGenerator {

  protected JPanel commonConfigPanel;
  protected CommonUiFormData commonUiFormData;
  protected List<Runnable> commonFieldsRunnableList = new ArrayList<>();

  protected AbstractUiStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  /**
   * Section related to config panel
   */
  protected JPanel buildCommonConfigCollapsedPanel() {
    JPanel collapsedPanel = StepGeneratorUtil.createWizardStepSubPanel();
    MouseAdapter listener = attachMouseListenerToConfigPanel();
    createCommonConfigLabel(collapsedPanel, 8, listener);
    return collapsedPanel;
  }

  private MouseAdapter attachMouseListenerToConfigPanel() {
    return new MouseAdapter() {
      private boolean expanded = false;
      @Override
      public void mouseClicked(MouseEvent e) {
        if (!isStepCompleted) {
          if (!expanded) {
            VALIDATOR.removeFieldValidatorsByProperty("panelTypeField", "configField");
            expandCommonConfigPanel();
            VALIDATOR.validateAll(commonConfigPanel);
          }
          else {
            saveCommonFields();
            mainFieldsRunnableList.forEach(Runnable::run);
            collapseCommonConfigPanel();
          }
          expanded = !expanded;
        }
      }
      @Override
      public void mouseEntered(MouseEvent e) {
        JLabel label = (JLabel)e.getComponent();
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.setToolTipText(WizardUiBundle.message("generator.common.expand.label"));
        label.setForeground(new Color(50, 130, 151));
      }
      @Override
      public void mouseExited(MouseEvent e) {
        JLabel label = (JLabel)e.getComponent();
        label.setForeground(null);
      }
    };
  }

  private void createCommonConfigLabel(JPanel collapsedPanel, int iconGap, MouseAdapter actionListener) {
    JLabel label = new JLabel() {
      @Override
      protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        setForeground(getCompletedFontColor.get());
      }
    };
    label.setText(WizardUiBundle.message("generator.common.config.label"));
    label.setFont(GeneralWizardConstants.ARIAL_BOLD_MEDIUM_FONT);
    label.setIcon(AllIcons.Testlum.BigTags.GearPlain);
    label.setIconTextGap(iconGap);
    collapsedPanel.add(label, BorderLayout.WEST);
    label.addMouseListener(actionListener);
  }

  protected void expandCommonConfigPanel() {
    GridBagConstraints gbc = new GridBagConstraints();
    ExpandUnderneathPanel panel = createCommonConfigExpandedPanel(gbc);
    JPanel collapsedPanel = createCommonConfigCollapsedPanel(gbc, panel);
    MouseAdapter actionListener = createMouseListenerForConfigPanel(() -> {
      saveCommonFields();
      collapseCommonConfigPanel();
    });
    createCommonConfigLabel(collapsedPanel, 13, actionListener);
    buildUiCommonFields(panel, commonUiFormData, gbc);
    addCommonUiConfigFields(gbc, panel);
    expandedConfigPanel.remove(commonConfigPanel);
    expandedConfigPanel.add(panel, 0);
    updateComponent(expandedConfigPanel);
    commonConfigPanel = panel;
  }

  public void collapseCommonConfigPanel() {
    JPanel collapsedPanel = buildCommonConfigCollapsedPanel();
    expandedConfigPanel.remove(0);
    expandedConfigPanel.add(collapsedPanel, 0);
    updateComponent(expandedConfigPanel);
    commonConfigPanel = collapsedPanel;
  }

  protected void buildUiCommonFields(ExpandUnderneathPanel panel, CommonUiFormData commonUiFormData, GridBagConstraints gbc) {
    commonFieldsRunnableList.clear();
    if (!(this instanceof NativeDeviceStepGenerator)) {
      createBaseUrlField(panel, commonUiFormData, gbc);
    }
    createFieldWithValidation(WizardUiBundle.message("generator.web.autoWait"), String.valueOf(commonUiFormData.getElementAutowait()), text -> commonUiFormData.setElementAutowait(Integer.parseInt(text)),
                              commonFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
    addRow(gbc);
    GridBagConstraints gbc2 = new GridBagConstraints();
    JPanel checkBoxesPanel = createCheckBoxesPanel(gbc2);
    //createEnabledCheckbox(commonUiFormData, gbc2, checkBoxesPanel);
    //createTakeScreenshotsCheckbox(commonUiFormData, gbc2, checkBoxesPanel);
    panel.add(checkBoxesPanel, gbc);
  }

  private void createBaseUrlField(ExpandUnderneathPanel panel, CommonUiFormData commonUiFormData, GridBagConstraints gbc) {
    ValidationRule urlValidationRule = (this instanceof WebStepGenerator) ? ValidationRule.WEB_URL : ValidationRule.URL;
    new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.web.url"), commonUiFormData.getBaseUrl()).nextRow()
      .withAction(commonUiFormData::setBaseUrl, commonFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY, urlValidationRule)
      .withClientProperty("panelTypeField", "configField")
      .build();
  }

  private void createEnabledCheckbox(CommonUiFormData commonUiFormData, GridBagConstraints gbc2, JPanel checkBoxesPanel) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.general.enabled"), gbc2, checkBoxesPanel, commonFieldsRunnableList,
                                     commonUiFormData::isEnabled, commonUiFormData::setEnabled, true);
  }

  private void createTakeScreenshotsCheckbox(CommonUiFormData commonUiFormData, GridBagConstraints gbc2, JPanel checkBoxesPanel) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.web.browser.screenShoots"), gbc2, checkBoxesPanel, commonFieldsRunnableList,
                                     commonUiFormData::isTakeScreenshots, commonUiFormData::setTakeScreenshots, true);
  }

  private void saveCommonFields() {
    if (commonFieldsRunnableList != null) {
      commonFieldsRunnableList.forEach(Runnable::run);
    }
  }

  protected abstract void addCommonUiConfigFields(GridBagConstraints gbc, ExpandUnderneathPanel panel);

  @Override
  public void changeStepCompleted() {
    super.changeStepCompleted();
    collapseCommonConfigPanel();
  }
}
