// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui;

import com.intellij.util.ui.JBUI;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;

public class SuffixTextField extends JTextField {

  private final String suffix;

  public SuffixTextField(String text, String suffix) {
    super(text);
    this.suffix = suffix;
    setOpaque(false);
    setBorder(new CompoundBorder(JBUI.Borders.empty(), new RoundedLineBorder(Color.LIGHT_GRAY, 1, 15)));
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

    super.paintComponent(g2);

    FontMetrics fm = g2.getFontMetrics();
    int x = getWidth() - fm.stringWidth(suffix) - 8;
    int y = (getHeight() + fm.getAscent()) / 2 - 2;

    g2.setColor(Color.LIGHT_GRAY);
    g2.drawString(suffix, x, y);

    g2.dispose();
  }

  @Override
  public Insets getInsets() {
    Insets insets = super.getInsets();
    return new Insets(
      1,
      8,
      1,
      insets.right + 15
    );
  }
}