// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.ui.listener;

import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.grid.util.CsvFieldsUtil;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.TableColumnModelEvent;
import javax.swing.event.TableColumnModelListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;

import static com.intellij.openapi.grid.contextMenu.ContextMenuCreator.configureContextMenu;

public class TableListeners {

  public static MouseAdapter getContextMenuListener(CustomJBTable table) {
    return new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        if (SwingUtilities.isRightMouseButton(e)) {
          int column = table.columnAtPoint(e.getPoint());
          int row = table.rowAtPoint(e.getPoint());
          configureContextMenu(table, e, column, row);
        }
      }
    };
  }


  public static TableColumnModelListener getModelChangeListener(final CustomJBTable table) {
    return new TableColumnModelListener() {
      @Override
      public void columnAdded(TableColumnModelEvent e) {
        Map<String, Integer> columnNameToSize = table.loadColumnWidthFromState();
        if (columnNameToSize.containsKey(table.getColumnName(e.getToIndex()))) {
          CsvFieldsUtil.setColumnDefaultWidthFromResizeState(e.getToIndex(), table, columnNameToSize);
        } else {
          CsvFieldsUtil.setColumnDefaultWidthOnAdd(e.getToIndex(), table);
        }
      }

      @Override
      public void columnRemoved(TableColumnModelEvent e) { }

      @Override
      public void columnMoved(TableColumnModelEvent e) { }

      @Override
      public void columnMarginChanged(ChangeEvent e) {
        if (!table.isInitialized()) {
          return;
        }
        table.saveColumnWidthToState();
      }

      @Override
      public void columnSelectionChanged(ListSelectionEvent e) { }
    };
  }
}
