// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import javax.swing.*;
import java.awt.*;

public class WizardStepPanel extends JPanel {

  private JButton deleteButton;

  public JButton getDeleteButton() {
    return deleteButton;
  }

  public void setDeleteButton(JButton deleteButton) {
    this.deleteButton = deleteButton;
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int strokeWidth = 2;
    int width = getWidth();

    g2.setColor(new Color(70, 73, 74));
    g2.setStroke(new BasicStroke(strokeWidth));
    g2.drawLine(2, 0, width - 3, 0);
    g2.dispose();

    super.paintComponent(g);
  }

}
