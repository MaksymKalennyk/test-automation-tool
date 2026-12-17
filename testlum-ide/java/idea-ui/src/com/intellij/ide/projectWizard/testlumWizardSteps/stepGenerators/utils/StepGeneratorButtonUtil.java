// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.ExpandUnderneathPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.WizardStepPanel;

import javax.swing.*;
import java.awt.*;

import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.checkForExpandedPanel;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils.findComponentWithClientProperty;

public class StepGeneratorButtonUtil {

  public static void repaintDeleteButton(Component content, boolean onlyOneLeft) {
    if (content instanceof WizardStepPanel wizardStepPanel && wizardStepPanel.getDeleteButton() != null) {
      JButton deleteButton = wizardStepPanel.getDeleteButton();
      deleteButton.setEnabled(!onlyOneLeft);
      deleteButton.setVisible(!onlyOneLeft);
      deleteButton.setForeground(onlyOneLeft ? new Color(170, 170, 170) : new Color(220, 80, 80));
      deleteButton.setBackground(onlyOneLeft ? new Color(63, 63, 63) : new Color(70, 73, 74));
      deleteButton.setToolTipText(onlyOneLeft ? WizardUiBundle.message("buttons.delete.alert") : WizardUiBundle.message("buttons.delete.tip"));
    }
  }

  public static void repaintRemoveButton(Component content, boolean onlyOneLeft) {
    JComponent expandedPanel = findComponentWithClientProperty(content, "WizardPanel_panelType", "expanded");
    if (checkForExpandedPanel(expandedPanel)) {
      ExpandUnderneathPanel expandedUnderneathPanel = (ExpandUnderneathPanel)expandedPanel;
      if (onlyOneLeft) {
        expandedUnderneathPanel.getButtonsPanel().remove(expandedUnderneathPanel.getRemoveButton());
      } else {
        expandedUnderneathPanel.getButtonsPanel().add(expandedUnderneathPanel.getRemoveButton());
      }
    }
  }

}
