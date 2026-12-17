// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

public class BlurPanel extends JPanel {
  private final Component backgroundComponent;
  private final float opacity;

  public BlurPanel(Component backgroundComponent, float opacity) {
    this.backgroundComponent = backgroundComponent;
    this.opacity = opacity;
    setOpaque(false);
  }

  @Override
  protected void paintComponent(Graphics g) {
    if (backgroundComponent != null) {
      BufferedImage img = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
      Graphics2D g2 = img.createGraphics();
      g2.translate(-getX(), -getY());
      backgroundComponent.paint(g2);
      g2.dispose();
      BufferedImage blurred = blur(img);
      Graphics2D g2d = (Graphics2D)g.create();
      Shape clip = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20);
      g2d.setClip(clip);
      g2d.setComposite(AlphaComposite.SrcOver.derive(opacity));
      g2d.drawImage(blurred, 0, 0, null);
      applyLighteningEffect(g2d);
      applyShadowEffect(g2d);
      g2d.dispose();
    }

    super.paintComponent(g);

    if (getBorder() != null) {
      Graphics2D g2d = (Graphics2D)g.create();
      getBorder().paintBorder(this, g2d, 0, 0, getWidth(), getHeight());
      g2d.dispose();
    }
  }

  private BufferedImage blur(BufferedImage image) {
    float[] matrix = {
      1f/16f, 2f/16f, 1f/16f,
      2f/16f, 4f/16f, 2f/16f,
      1f/16f, 2f/16f, 1f/16f
    };
    BufferedImageOp op = new ConvolveOp(new Kernel(3, 3, matrix));
    return op.filter(image, null);
  }

  private void applyShadowEffect(Graphics2D g2d) {
    Color shadowColor = new Color(50, 50, 50, 150);
    g2d.setColor(shadowColor);
  }

  private void applyLighteningEffect(Graphics2D g2d) {
    Color lighteningColor = new Color(76, 76, 76, 80);
    g2d.setColor(lighteningColor);
    g2d.fillRect(0, 0, getWidth(), getHeight());
  }
}