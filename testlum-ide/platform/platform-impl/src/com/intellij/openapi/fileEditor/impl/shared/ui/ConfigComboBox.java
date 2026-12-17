// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

public class ConfigComboBox extends JComboBox<String> {

  private static final Color BACKGROUND = new JBColor(new Color(0x454647), new Color(0x454647));
  private static final Color BORDER_COLOR = new JBColor(new Color(0x8E8E8E), new Color(0x8E8E8E));
  private static final Color FOREGROUND = new JBColor(new Color(0xFFFFFF), new Color(0xFFFFFF));
  private static final Color ARROW_COLOR = new JBColor(new Color(0xC0BEC2), new Color(0xC0BEC2));
  private static final Color DROPDOWN_BG = new JBColor(new Color(0x3E3F40), new Color(0x3E3F40));
  private static final Color SELECTION_BG = new JBColor(new Color(0x2F65CA), new Color(0x2F65CA));

  private static final Color DISABLED_BACKGROUND = new JBColor(new Color(0x3C3F41), new Color(0x3C3F41));
  private static final Color DISABLED_FOREGROUND = new JBColor(new Color(0x808080), new Color(0x808080));
  private static final Color DISABLED_BORDER_COLOR = new JBColor(new Color(0x646464), new Color(0x646464));

  private static final int RADIUS = 15;

  public ConfigComboBox(String[] items) {
    super(items);
    setOpaque(false);
    setBackground(BACKGROUND);
    setForeground(FOREGROUND);
    setFont(JBFont.medium().deriveFont(13f));
    setBorder(JBUI.Borders.empty(0, 10, 0, 10));
    setUI(createCustomUI());
    setRenderer(createRenderer());
    setFocusable(false);
  }

  private ListCellRenderer<? super String> createRenderer() {
    return new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                    boolean isSelected, boolean cellHasFocus) {
        JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        label.setFont(JBFont.medium().deriveFont(13f));
        label.setBorder(new EmptyBorder(6, 10, 6, 10));
        label.setOpaque(true);
        label.setBackground(isSelected ? SELECTION_BG : DROPDOWN_BG);
        label.setForeground(FOREGROUND);
        return label;
      }
    };
  }

  private BasicComboBoxUI createCustomUI() {
    return new BasicComboBoxUI() {
      @Override
      protected JButton createArrowButton() {
        JButton button = new JButton() {
          @Override
          public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = 8;
            int w = getWidth();
            int h = getHeight();

            int x = (w - size) / 2;
            int y = (h - size) / 2;

            Polygon arrow = new Polygon();
            arrow.addPoint(x, y);
            arrow.addPoint(x + size, y);
            arrow.addPoint(x + size / 2, y + size - 2);

            g2.setColor(ConfigComboBox.this.isEnabled() ? ARROW_COLOR : DISABLED_FOREGROUND);
            g2.fillPolygon(arrow);
            g2.dispose();
          }
        };
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(25, 100));
        return button;
      }

      @Override
      public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
      }

      @Override
      public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
        Object selectedItem = comboBox.getSelectedItem();
        if (selectedItem == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(comboBox.getFont());
        g2.setColor(comboBox.isEnabled() ? FOREGROUND : DISABLED_FOREGROUND);
        FontMetrics fm = g2.getFontMetrics();
        int textY = (comboBox.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(selectedItem.toString(), 10, textY);
        g2.dispose();
      }
    };
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    if (isEnabled()) {
      g2.setColor(BACKGROUND);
    } else {
      g2.setColor(DISABLED_BACKGROUND);
    }
    g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
    if (isEnabled()) {
      g2.setColor(BORDER_COLOR);
    } else {
      g2.setColor(DISABLED_BORDER_COLOR);
    }
    g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, RADIUS, RADIUS);
    g2.dispose();
    super.paintComponent(g);
  }
}