// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.util.ui.JBUI;

import javax.swing.border.AbstractBorder;
import java.awt.*;

public class RoundedLineBorder extends AbstractBorder {
  private final Color color;
  private final int arc;
  private final int thickness;

  public RoundedLineBorder(Color color, int thickness, int arc) {
    this.color = color;
    this.arc = arc;
    this.thickness = thickness;
  }

  @Override
  public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(color);

    int inset = (thickness + 1) / 2;
    g2.setStroke(new BasicStroke(thickness));
    g2.drawRoundRect(x + inset, y + inset, width - 2 * inset, height - 2 * inset, arc, arc);

    g2.dispose();
  }


  @Override
  public Insets getBorderInsets(Component c) {
    return JBUI.insets(8, 16);
  }

  @Override
  public Insets getBorderInsets(Component c, Insets insets) {
    insets.set(8, 16, 8, 16);
    return insets;
  }
}