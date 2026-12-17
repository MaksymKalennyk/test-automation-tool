// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui;

import com.intellij.ui.components.JBPanel;

import java.awt.*;

public class RoundedPanel extends JBPanel {

  private Color panelColor;

  public RoundedPanel(Color panelColor) {
    this.panelColor = panelColor;
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int arc = 15;
    int width = getWidth();
    int height = getHeight();

    g2.setColor(panelColor);
    g2.fillRoundRect(0, 0, width - 1, height - 1, arc, arc);

    g2.dispose();
  }
}
