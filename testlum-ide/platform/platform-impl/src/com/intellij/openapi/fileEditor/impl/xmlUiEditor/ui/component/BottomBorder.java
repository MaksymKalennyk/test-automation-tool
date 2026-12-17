// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.util.ui.JBUI;

import javax.swing.border.AbstractBorder;
import java.awt.*;

public class BottomBorder extends AbstractBorder {
  private final Color color;
  private final int thickness;

  public BottomBorder(Color color, int thickness) {
    this.color = color;
    this.thickness = thickness;
  }

  @Override
  public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
    super.paintBorder(c, g, x, y, width, height);

    g.setColor(color);
    g.fillRect(x, y + height - thickness, width, thickness);
  }

  @Override
  public Insets getBorderInsets(Component c) {
    return JBUI.insetsBottom(thickness);
  }

  @Override
  public Insets getBorderInsets(Component c, Insets insets) {
    insets.left = 0;
    insets.right = 0;
    insets.top = 0;
    insets.bottom = thickness;
    return insets;
  }
}

