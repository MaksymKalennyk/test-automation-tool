// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;

import java.awt.*;

public class ConfigRoundedPanel extends JBPanel<ConfigRoundedPanel> {

  private int bottomOffset;
  private int roundAngle;
  private Color bgColor = getBackground();

  public ConfigRoundedPanel(LayoutManager layoutManager, int bottomOffset, int roundAngle) {
    super(layoutManager);
    this.bottomOffset = bottomOffset;
    this.roundAngle = roundAngle;
  }

  public ConfigRoundedPanel(int bottomOffset, int roundAngle,  Color bgColor) {
    super();
    this.bottomOffset = bottomOffset;
    this.roundAngle = roundAngle;
    this.bgColor = bgColor;
  }

  public ConfigRoundedPanel(LayoutManager layoutManager, int bottomOffset, int roundAngle,  Color bgColor) {
    super(layoutManager);
    this.bottomOffset = bottomOffset;
    this.roundAngle = roundAngle;
    this.bgColor = bgColor;
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    try {
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setColor(bgColor);
      int bottomOffset = JBUI.scale(this.bottomOffset);
      int arc = JBUI.scale(roundAngle);
      g2.fillRoundRect(0, 0, getWidth(), getHeight() - bottomOffset, arc, arc);
    } finally {
      g2.dispose();
    }
  }

}
