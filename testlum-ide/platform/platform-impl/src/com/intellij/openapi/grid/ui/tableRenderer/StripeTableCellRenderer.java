// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.ui.tableRenderer;

import com.intellij.openapi.grid.ui.CustomJBTable;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.*;

public class StripeTableCellRenderer extends DefaultTableCellRenderer {

  private final CustomJBTable table;

  public StripeTableCellRenderer(CustomJBTable table) {
    this.table = table;
    setOpaque(true);
  }

  @Override
  public Component getTableCellRendererComponent(
    JTable tbl, Object value, boolean isSelected, boolean hasFocus,
    int row, int column) {

    Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);

    if (isSelected) {
      c.setBackground(SELECTION_COLOR);
      c.setForeground(Color.WHITE);
    } else if (row == table.getHoveredRow()) {
      c.setBackground(HOVER_COLOR);
      c.setForeground(Color.WHITE);
    } else {
      c.setBackground(row % 2 == 0 ? EVEN_ROW : ODD_ROW);
      c.setForeground(Color.LIGHT_GRAY);
    }

    if (c instanceof JLabel) {
      JLabel lbl = (JLabel) c;
      lbl.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 0, 1, 1, CELL_BORDER),
        BorderFactory.createEmptyBorder(0, 8, 0, 8)
      ));
    }

    return c;
  }
}
