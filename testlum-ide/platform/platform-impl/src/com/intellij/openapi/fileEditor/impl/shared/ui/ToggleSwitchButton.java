// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import javax.swing.*;
import java.awt.*;

public class ToggleSwitchButton extends JToggleButton {
  private static final int WIDTH = 40;
  private static final int HEIGHT = 22;
  private static final int PADDING = 3;

  public ToggleSwitchButton(boolean selected) {
    setPreferredSize(new Dimension(WIDTH, HEIGHT));
    setOpaque(false);
    setFocusPainted(false);
    setBorderPainted(false);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    setText(null);
    setModel(new DefaultButtonModel());
    setSelected(selected);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int arc = HEIGHT;
    int knobSize = HEIGHT - PADDING * 2;

    if (isSelected()) {
      g2.setColor(new Color(66, 133, 250));
    } else {
      g2.setColor(new Color(100, 100, 100));
    }
    g2.fillRoundRect(0, 0, WIDTH, HEIGHT, arc, arc);

    int knobX = isSelected() ? WIDTH - knobSize - PADDING : PADDING;
    g2.setColor(Color.WHITE);
    g2.fillOval(knobX, PADDING, knobSize, knobSize);

    g2.dispose();
  }
}
