// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.dnd;

import javax.swing.JComponent;
import java.awt.*;
import java.awt.image.BufferedImage;

public class GhostGrassPane extends JComponent {

  private BufferedImage image;

  public GhostGrassPane() {
    setOpaque(false);
  }

  public void setImage(BufferedImage image) {
    this.image = image;
  }

  @Override
  protected void paintComponent(Graphics g) {
    if (image != null) {
      Graphics2D g2 = (Graphics2D) g;
      g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
      g2.drawImage(image, 0, 0, null);
    }
  }
}
