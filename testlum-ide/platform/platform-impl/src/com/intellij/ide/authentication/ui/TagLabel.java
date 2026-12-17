// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.ui;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;

import java.awt.*;

public class TagLabel extends JBLabel {

  private final JBColor bgColor;

  public TagLabel(String text, JBColor bgColor, JBColor fgColor) {
    super(text);
    this.bgColor = bgColor;
    setOpaque(false);
    setBorder(JBUI.Borders.empty(2, 8));
    setFont(JBUI.Fonts.label(13f).asPlain());
    setForeground(fgColor);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(bgColor);
    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
    g2.dispose();
    super.paintComponent(g);
  }

}
