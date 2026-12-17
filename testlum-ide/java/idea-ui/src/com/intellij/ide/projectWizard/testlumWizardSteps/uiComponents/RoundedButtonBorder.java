// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents;

import javax.swing.border.Border;
import java.awt.*;

public class RoundedButtonBorder implements Border {
  private final int radius;
  private final Color color;
  private final int thickness;

  public RoundedButtonBorder(int radius, Color color, int thickness) {
    this.radius = radius;
    this.color = color;
    this.thickness = thickness;
  }

  @Override
  public Insets getBorderInsets(Component c) {
    return new Insets(radius, radius, radius, radius);
  }

  @Override
  public boolean isBorderOpaque() {
    return false;
  }

  @Override
  public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setColor(color);
    g2.setStroke(new BasicStroke(thickness));
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    int inset = (thickness + 1) / 2;
    g2.drawRoundRect(x + inset, y + inset, width - 2 * inset, height - 2 * inset, radius, radius);
    g2.dispose();
  }
}
