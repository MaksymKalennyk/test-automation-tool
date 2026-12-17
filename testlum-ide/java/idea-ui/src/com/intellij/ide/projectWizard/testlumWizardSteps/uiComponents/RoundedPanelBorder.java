// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents;

import javax.swing.border.AbstractBorder;
import java.awt.*;

public class RoundedPanelBorder extends AbstractBorder {
  private final Color color;
  private final int thickness;
  private final int radius;

  public RoundedPanelBorder(Color color, int thickness, int radius) {
    this.color = color;
    this.thickness = thickness;
    this.radius = radius;
  }

  @Override
  public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    Graphics2D g2d = (Graphics2D) g;
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    g2d.setColor(color);
    g2d.setStroke(new BasicStroke(thickness));

    int adjustedX = x + thickness / 2;
    int adjustedY = y + thickness / 2;
    int adjustedWidth = width - thickness;
    int adjustedHeight = height - thickness;

    g2d.drawRoundRect(adjustedX, adjustedY, adjustedWidth, adjustedHeight, radius, radius);
  }

  @Override
  public Insets getBorderInsets(Component c) {
    return new Insets(thickness, thickness, thickness, thickness);
  }
}