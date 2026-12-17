// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.util.text.Strings;

import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.atomic.AtomicInteger;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.NEW_COLUMN_DEFAULT_NAME;

public class AddColumnAfterHandler extends AbstractTableEventHandler{

  @Override
  protected void handle(CustomJBTable table, ActionEvent event, MenuDataHolder dataHolder) {
    int column = dataHolder.getColumn();
    int insertIndex = column + 1;
    String columnName = Strings.isEmptyOrSpaces(dataHolder.getName()) ? NEW_COLUMN_DEFAULT_NAME : dataHolder.getName();
    addColumnToUiCsvTable(table, dataHolder, insertIndex, columnName);
    addColumnToCsvMatrix(table, dataHolder, insertIndex, columnName);
  }

  private void addColumnToUiCsvTable(CustomJBTable table, MenuDataHolder dataHolder, int insertIndex, String columnName) {
    DefaultTableModel model = (DefaultTableModel)table.getModel();
    model.setDataVector(addNewRows(table, dataHolder, insertIndex),
                        addNewColumn(table, insertIndex, columnName));
  }

  private void addColumnToCsvMatrix(CustomJBTable table, MenuDataHolder dataHolder, int insertIndex, String columnName) {
    List<List<CsvCell>> data = table.getCsvTable().getCsvData();
    if (data.isEmpty()) {
      data.add(new ArrayList<>(List.of(new CsvCell(columnName))));
      return;
    }
    data.get(0).add(insertIndex, new CsvCell(columnName));
    AtomicInteger counter = new AtomicInteger();
    data.stream()
      .skip(1)
      .forEach(r -> r.add(insertIndex, new CsvCell(dataHolder.getValues() == null ? null : dataHolder.getValues().get(counter.getAndIncrement()))));
  }

  private Vector<String> addNewColumn(CustomJBTable table, int insertIndex, String columnName) {
    Vector<String> newColumns = new Vector<>();
    for (int i = 0; i < table.getColumnCount(); i++) {
      newColumns.add(table.getColumnName(i));
    }
    newColumns.add(insertIndex, columnName);
    return newColumns;
  }

  private Vector<Vector<Object>> addNewRows(CustomJBTable table, MenuDataHolder dataHolder, int insertIndex) {
    Vector<Vector<Object>> newData = new Vector<>();
    for (int i = 0; i < table.getRowCount(); i++) {
      Vector<Object> newRow = new Vector<>();
      for (int j = 0; j < table.getColumnCount(); j++) {
        newRow.add(table.getValueAt(i, j));
      }
      newRow.add(insertIndex, dataHolder.getValues() == null ? null : dataHolder.getValues().get(i));
      newData.add(newRow);
    }
    return newData;
  }
}
