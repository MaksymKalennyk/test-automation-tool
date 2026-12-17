// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.Label;
import com.intellij.openapi.options.FontSize;

import javax.swing.*;
import java.awt.*;

public class PanelTitleIconLabel extends Label {

  private final AbstractStepGenerator stepGenerator;

  public PanelTitleIconLabel(AbstractStepGenerator stepGenerator, String tagName) {
    super(tagName, FontSize.X_LARGE, getPanelIcon(stepGenerator));
    this.stepGenerator = stepGenerator;
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    setIcon(getPanelIcon(stepGenerator));
  }

  private static Icon getPanelIcon(AbstractStepGenerator stepGenerator) {
    if (stepGenerator.isStepCompleted()) return AllIcons.Actions.GreenCheckmark;
    if (stepGenerator.isShowErrorIcon()) return AllIcons.General.ErrorDialog;
    return null;
  }
}
