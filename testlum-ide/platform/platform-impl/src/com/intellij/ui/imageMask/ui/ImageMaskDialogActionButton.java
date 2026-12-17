// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ui.imageMask.ui;

import com.intellij.ui.JBColor;
import com.intellij.util.IconUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.function.BooleanSupplier;

public class ImageMaskDialogActionButton extends JLabel {

  private final Color bgColor = new JBColor(new Color(65, 68, 73), new Color(65, 68, 73));
  private final Color disabledBgColor = new JBColor(new Color(25, 25, 25), new Color(25, 25, 25));

  private boolean isHovered = false;
  private final BooleanSupplier isEnabledSupplier;

  private final Icon activeIcon;
  private final Icon disabledIcon;

  public ImageMaskDialogActionButton(Icon icon, String tooltip, Runnable buttonAction, BooleanSupplier isEnabledSupplier) {
    this.isEnabledSupplier = isEnabledSupplier;
    this.activeIcon = IconUtil.colorize(icon, Color.WHITE);
    this.disabledIcon = IconUtil.colorize(icon, Color.GRAY);

    setIcon(IconUtil.colorize(activeIcon, Color.WHITE));
    setToolTipText(tooltip);
    setHorizontalAlignment(CENTER);
    setPreferredSize(new Dimension(32, 32));

    addMouseListener(getButtonMouseListener(buttonAction));
  }

  private MouseListener getButtonMouseListener(Runnable buttonAction) {
    return new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        if (isEnabledSupplier.getAsBoolean()) {
          buttonAction.run();
        }
      }

      @Override
      public void mouseEntered(MouseEvent e) {
        if (isEnabledSupplier.getAsBoolean()) {
          isHovered = true;
          repaint();
        }
      }

      @Override
      public void mouseExited(MouseEvent e) {
        isHovered = false;
        repaint();
      }
    };
  }

  @Override
  protected void paintComponent(Graphics g) {
    boolean enabled = isEnabledSupplier.getAsBoolean();
    Graphics2D g2d = (Graphics2D) g.create();
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    if (enabled) {
      setEnabledButtonStyle(g2d);
    } else {
      setDisabledButtonStyle(g2d);
    }
    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
    g2d.dispose();
    super.paintComponent(g);
  }

  private void setEnabledButtonStyle(Graphics2D g2d) {
    g2d.setColor(isHovered ? new Color(70, 73, 78) : bgColor);
    setIcon(activeIcon);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
  }

  private void setDisabledButtonStyle(Graphics2D g2d) {
    g2d.setColor(disabledBgColor);
    setIcon(disabledIcon);
    setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
  }
}