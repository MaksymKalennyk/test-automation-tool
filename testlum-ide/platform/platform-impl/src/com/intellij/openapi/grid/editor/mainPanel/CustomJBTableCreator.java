// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.mainPanel;

import com.intellij.openapi.grid.editor.CsvPreviewFileEditor;
import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.entity.CsvTable;
import com.intellij.openapi.grid.ui.CustomJBTable;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.Map;

import static com.intellij.openapi.grid.util.CsvUtils.*;

public class CustomJBTableCreator {

  public static CustomJBTable createTableWithCsvData(CsvTable csvTable, CsvPreviewFileEditor fileEditor) {
    DefaultTableModel tableModel = new DefaultTableModel(getDataFromCsvTable(csvTable), getColumnsFromCsvTable(csvTable)) {
      @Override
      public void setValueAt(Object aValue, int row, int column) {
        super.setValueAt(aValue, row, column);
      }
    };
    tableModel.addTableModelListener(new CustomTableModelListener(fileEditor));
    CustomJBTable uiTable = new CustomJBTable(tableModel, csvTable, fileEditor);
    uiTable.setRowSelectionAllowed(true);
    uiTable.setColumnSelectionAllowed(false);
    uiTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    uiTable.setFillsViewportHeight(true);
    return uiTable;
  }

  private record CustomTableModelListener(CsvPreviewFileEditor fileEditor) implements TableModelListener {

    @Override
    public void tableChanged(TableModelEvent e) {
      if (e.getType() == TableModelEvent.UPDATE) {
        CsvTable csvTable = fileEditor.getCsvTable();
        int row = e.getFirstRow();
        int column = e.getColumn();
        if (row != -1 && column != -1) {
          DefaultTableModel tableModel = (DefaultTableModel)e.getSource();
          Object newValue = tableModel.getValueAt(row, column);

          List<List<CsvCell>> dataTable = csvTable.getCsvData();
          if (dataTable.size() <= row) return;
          List<CsvCell> dataRow = dataTable.get(row + 1);
          if (newValue instanceof String stringValue) {
            dataRow.get(column).setValue((stringValue));
          }
          else if (newValue == null) {
            dataRow.get(column).setValue(null);
          }
        }
      }
    }
  }
}
