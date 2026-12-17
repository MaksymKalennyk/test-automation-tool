// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.grid.editor.listener.VariationColumnNameTracker;
import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.grid.util.CsvMetadataUtil;
import com.intellij.openapi.grid.util.CustomJBTableUtils;
import com.intellij.openapi.project.Project;

import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Optional;
import java.util.Vector;

public class RemoveSelectedColumnHandler extends AbstractTableEventHandler {

  @Override
  protected void handle(CustomJBTable table, ActionEvent event, MenuDataHolder dataHolder) {
    int column = dataHolder.getColumn();
    if (column >= 0 && column < table.getColumnModel().getColumnCount()) {
      DefaultTableModel model = (DefaultTableModel)table.getModel();
      Vector<String> newColumns = new Vector<>();
      for (int i = 0; i < table.getColumnCount(); i++) {
        newColumns.add(table.getColumnName(i));
      }
      newColumns.remove(column);

      Vector<Vector<Object>> newData = new Vector<>();
      for (int i = 0; i < table.getRowCount(); i++) {
        Vector<Object> newRow = new Vector<>();
        for (int j = 0; j < table.getColumnCount(); j++) {
          newRow.add(table.getValueAt(i, j));
        }
        newRow.remove(column);
        if (!newRow.isEmpty()) {
          newData.add(newRow);
        }
      }
      Optional<String> csvFileName = CustomJBTableUtils.getFileNameFromCsvFilePath(table);
      csvFileName.ifPresent(fileName -> table.removeColumnWidthEntry(table.getColumnName(column)));
      model.setDataVector(newData, newColumns);
      List<List<CsvCell>> csvCellTable = table.getCsvTable().getCsvData();
      if (newColumns.isEmpty()) {
        csvCellTable.clear();
      } else {
        csvCellTable.forEach(r -> r.remove(column));
      }
    }
    CsvMetadataUtil.handleColumnRemoving(table, column);
    Project project = ActiveProjectHolder.getActiveProject();
    VariationColumnNameTracker.getInstance(project)
      .onColumnDeleted(table.getCsvFileEditor().getFile(), column);
  }
}
