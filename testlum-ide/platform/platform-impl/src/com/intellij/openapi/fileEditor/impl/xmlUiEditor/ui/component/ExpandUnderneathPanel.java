// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import javax.swing.*;

public class ExpandUnderneathPanel extends WizardStepPanel {

  private JPanel buttonsPanel;
  private JButton removeButton ;

  public JPanel getButtonsPanel() {
    return buttonsPanel;
  }

  public void setButtonsPanel(JPanel buttonsPanel) {
    this.buttonsPanel = buttonsPanel;
  }

  public JButton getRemoveButton() {
    return removeButton;
  }

  public void setRemoveButton(JButton removeButton) {
    this.removeButton = removeButton;
  }
}
