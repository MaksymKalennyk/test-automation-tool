// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {
  private Color backgroundColor;
  private Color borderColor;
  private int cornerRadius = 15;
  private int strokeWidth = 1;
  private int topMargin;
  private int bottomMargin;

  public RoundedPanel(LayoutManager layout, int radius) {
    super(layout);
    cornerRadius = radius;
  }

  public RoundedPanel(LayoutManager layout, int radius, Color bgColor) {
    super(layout);
    cornerRadius = radius;
    backgroundColor = bgColor;
  }

  public RoundedPanel(int radius) {
    super();
    cornerRadius = radius;
  }

  public RoundedPanel(int radius, Color bgColor) {
    cornerRadius = radius;
    backgroundColor = bgColor;
  }

  public RoundedPanel(int radius, Color bgColor, Color brColor, int strokeWidth) {
    super();
    cornerRadius = radius;
    backgroundColor = bgColor;
    borderColor = brColor;
    this.strokeWidth = strokeWidth;
  }

  public RoundedPanel(int radius, Color bgColor, Color brColor, int strokeWidth, int topMargin, int bottomMargin) {
    super();
    cornerRadius = radius;
    backgroundColor = bgColor;
    borderColor = brColor;
    this.strokeWidth = strokeWidth;
    this.topMargin = topMargin;
    this.bottomMargin = bottomMargin;
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Dimension arcs = new Dimension(cornerRadius, cornerRadius);
    int width = getWidth();
    int height = getHeight();
    Graphics2D graphics = (Graphics2D)g;
    graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int bgHeight = height - topMargin - bottomMargin;

    if (backgroundColor != null) {
      graphics.setColor(backgroundColor);
      graphics.fillRoundRect(0, topMargin, width - 1, bgHeight - 1,  arcs.width, arcs.height);
      //graphics.fillRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height); //paint background
    }

    if (borderColor != null) {
      graphics.setColor(borderColor);
      graphics.setStroke(new BasicStroke(strokeWidth));
      int inset = (strokeWidth + 1) / 2;
      graphics.drawRoundRect(inset, topMargin + inset, width - 2 * inset, bgHeight - 2 * inset, arcs.width, arcs.height);
      //graphics.drawRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height); //paint border
    }
  }

  protected Color getBackgroundColor() {
    return backgroundColor;
  }

  protected Color getBorderColor() {
    return borderColor;
  }

  protected int getCornerRadius() {
    return cornerRadius;
  }

  protected int getStrokeWidth() {
    return strokeWidth;
  }

  public void setBorderColor(Color borderColor) {
    this.borderColor = borderColor;
  }
}