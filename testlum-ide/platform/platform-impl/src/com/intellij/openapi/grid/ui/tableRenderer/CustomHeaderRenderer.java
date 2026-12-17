// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.ui.tableRenderer;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class CustomHeaderRenderer extends DefaultTableCellRenderer {

  public CustomHeaderRenderer(JTableHeader header) {
    setHorizontalAlignment(CENTER);
    setFont(header.getFont().deriveFont(Font.BOLD, 13f));
    setBackground(new Color(35, 35, 35));
    setForeground(Color.WHITE);
    setOpaque(true);
  }

  @Override
  public Component getTableCellRendererComponent(
    JTable table, Object value, boolean isSelected, boolean hasFocus,
    int row, int column) {

    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
    setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(60, 60, 60)));
    return this;
  }

}