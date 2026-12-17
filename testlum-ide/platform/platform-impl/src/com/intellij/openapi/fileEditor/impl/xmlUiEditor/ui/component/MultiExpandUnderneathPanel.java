// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import javax.swing.*;
import java.awt.*;

public class MultiExpandUnderneathPanel extends JPanel {

  private float alpha = 0f;

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
    super.paintComponent(g2);
    g2.dispose();
  }

  @Override
  public void paint(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
    super.paint(g2);
    g2.dispose();
  }

  public void setAlpha(float alpha) {
    this.alpha = Math.max(0f, Math.min(1f, alpha));
    repaint();
  }

  public float getAlpha() {
    return alpha;
  }
}
