// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;

import javax.swing.*;
import java.awt.*;

public class TriangleIconLabel extends JLabel {

  private final AbstractStepGenerator stepGenerator;

  public TriangleIconLabel(AbstractStepGenerator stepGenerator) {
    super(AllIcons.Actions.CollapsedTriangle);
    this.stepGenerator = stepGenerator;
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    setIcon(stepGenerator.isPanelExpanded() ? AllIcons.Actions.ExpandedTriangle : AllIcons.Actions.CollapsedTriangle);
  }
}