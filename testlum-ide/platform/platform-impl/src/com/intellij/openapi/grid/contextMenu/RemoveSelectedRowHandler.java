// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import com.intellij.openapi.grid.ui.CustomJBTable;

import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;

public class RemoveSelectedRowHandler extends AbstractTableEventHandler {

  @Override
  protected void handle(CustomJBTable table, ActionEvent event, MenuDataHolder dataHolder) {
    int row = dataHolder.getRow();
    DefaultTableModel model = (DefaultTableModel)table.getModel();
    if (row >= 0 && row < model.getRowCount()) {
      model.removeRow(row);
      table.getCsvTable().getCsvData().remove(row + 1);
    }
  }

}
