// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedPanel;

import java.awt.*;
import java.util.function.Supplier;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.XML_NODE_RADIUS;

public class StepRoundedPanel extends RoundedPanel {

  private final Supplier<Color> borderColorSupplier;

  public StepRoundedPanel(Color bgColor, Supplier<Color> getCompletedBorderColor) {
    super(XML_NODE_RADIUS, bgColor, getCompletedBorderColor.get(), 2);
    borderColorSupplier = getCompletedBorderColor;
  }

  @Override
  protected void paintComponent(Graphics g) {
    setBorderColor(borderColorSupplier.get());
    super.paintComponent(g);
  }
}
