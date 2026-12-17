// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import javax.swing.*;
import java.awt.*;

public class TagLabel extends JLabel {
  private String fullText;

  public TagLabel(String text, Icon icon, int horizontalAlignment) {
    super(text, icon, horizontalAlignment);
    this.fullText = text;
  }

  @Override
  protected void paintComponent(Graphics g) {
    FontMetrics fm = g.getFontMetrics();
    int availableWidth = getWidth() - getIconTextGap() - (getIcon() != null ? getIcon().getIconWidth() : 0);

    String clippedText = SwingUtilities.layoutCompoundLabel(
      this, fm, fullText, getIcon(),
      getVerticalAlignment(), getHorizontalAlignment(),
      getVerticalTextPosition(), getHorizontalTextPosition(),
      new Rectangle(availableWidth, getHeight()),
      new Rectangle(), new Rectangle(), getIconTextGap()
    );

    setText(clippedText);
    super.paintComponent(g);
  }

  public void setFullText(String text) {
    this.fullText = text;
    setText(text);
    repaint();
  }
}
