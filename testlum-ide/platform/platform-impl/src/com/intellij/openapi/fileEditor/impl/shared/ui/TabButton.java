// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class TabButton extends JToggleButton {

  private final Color baseColor = new Color(0x3C3F41);
  private final Color baseColorDarker = new Color(0x353739);

  private final Color hoverColor = new Color(0x4B4E50);
  private final Color hoverColorDarker = new Color(0x424547);

  private final Color pressedColor = new Color(0x303234);
  private final Color pressedColorDarker = new Color(0x2A2C2E);

  private final Color selectedColor = new Color(0x45494B);
  private final Color selectedColorDarker = new Color(0x3F4244);

  private final Color foregroundColor = new Color(0xBBBBBB);
  private final Color disabledTextColor = new Color(0x888888);

  private final Color selectedBorderColor = new Color(253, 130, 0);

  private int cornerRadius = 12;
  private int borderThickness = 2;

  public TabButton(String text) {
    super(text);
    setForeground(foregroundColor);
    setFont(new Font("Inter", Font.PLAIN, 14));
    setContentAreaFilled(false);
    setBorderPainted(false);
    setFocusPainted(false);
    setOpaque(false);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    setRendererInstructions(g2);
    int width = getWidth();
    int height = getHeight();
    ButtonModel model = updateButtonsModel(g2, height);
    g2.fill(new RoundRectangle2D.Double(0, 0, width, height, cornerRadius, cornerRadius));
    setButtonBorder(model, g2, width, height);
    g2.dispose();
    super.paintComponent(g);
  }

  private static void setRendererInstructions(Graphics2D g2) {
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
  }

  private ButtonModel updateButtonsModel(Graphics2D g2, int height) {
    ButtonModel model = getModel();
    if (!model.isEnabled()) {
      applyDisabledStyle(g2, height);
    } else {
      setForeground(foregroundColor);
      if (model.isPressed()) {
        applyPressedStyle(g2, height);
      } else if (model.isSelected()) {
        applySelectedStyle(g2, model, height);
      } else if (model.isRollover()) {
        applyUnselectedRolloverStyle(g2, height);
      } else {
        applyNormalStyle(g2, height);
      }
    }
    return model;
  }

  private void applyNormalStyle(Graphics2D g2, int height) {
    setGradientPaint(g2, baseColor, height, baseColorDarker);
  }

  private void applyUnselectedRolloverStyle(Graphics2D g2, int height) {
    setGradientPaint(g2, hoverColor, height, hoverColorDarker);
  }

  private void applySelectedStyle(Graphics2D g2, ButtonModel model, int height) {
    setGradientPaint(g2, model.isRollover() ? hoverColor : selectedColor, height,
                     model.isRollover() ? hoverColorDarker : selectedColorDarker);
  }

  private void applyPressedStyle(Graphics2D g2, int height) {
    setGradientPaint(g2, pressedColor, height, pressedColorDarker);
  }

  private void setGradientPaint(Graphics2D g2, Color firstColor, int height, Color secondColor) {
    g2.setPaint(new GradientPaint(0, 0, firstColor, 0, height, secondColor));
  }

  private void applyDisabledStyle(Graphics2D g2, int height) {
    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
    setForeground(disabledTextColor);
    applyNormalStyle(g2, height);
  }

  private void setButtonBorder(ButtonModel model, Graphics2D g2, int width, int height) {
    if (isSelected() && model.isEnabled()) {
      g2.setColor(selectedBorderColor);
      g2.setStroke(new BasicStroke(borderThickness));
      int inset = borderThickness / 2;
      g2.draw(new RoundRectangle2D
        .Double(inset, inset,
                width - borderThickness, height - borderThickness,
                cornerRadius, cornerRadius
      ));
    }
  }

  @Override
  public Dimension getPreferredSize() {
    Dimension size = super.getPreferredSize();
    size.width += 15;
    size.height += 5;
    return size;
  }
}