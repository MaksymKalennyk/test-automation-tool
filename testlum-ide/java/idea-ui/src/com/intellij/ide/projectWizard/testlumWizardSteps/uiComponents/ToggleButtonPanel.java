// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents;

import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.CustomWizardButtonsFactory;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

public class ToggleButtonPanel extends JPanel {
  private JButton currentButton;

  private JButton doneButton;
  private JButton changeButton;

  public ToggleButtonPanel(Runnable updateCompletedAction, Supplier<Boolean> isStepInvalid) {
    setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
    setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 3));

    doneButton = CustomWizardButtonsFactory.createConfigDoneButton();
    changeButton = CustomWizardButtonsFactory.createConfigChangeButton(getBackground());

    currentButton = doneButton;
    add(currentButton, BorderLayout.WEST);

    doneButton.addActionListener(e -> switchButton(changeButton, updateCompletedAction, isStepInvalid));
    changeButton.addActionListener(e -> switchButton(doneButton, updateCompletedAction, null));
  }

  private void switchButton(JButton newButton, Runnable updateCompletedAction, Supplier<Boolean> isStepInvalid) {
    if (isStepInvalid != null && isStepInvalid.get()) {
      return;
    }
    updateCompletedAction.run();
    remove(currentButton);
    currentButton = newButton;
    add(newButton, BorderLayout.WEST);
  }
}
