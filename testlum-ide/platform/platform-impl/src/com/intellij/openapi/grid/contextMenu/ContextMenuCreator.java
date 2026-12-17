// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import com.intellij.openapi.grid.editor.mainPanel.TableToolBarCreator;
import com.intellij.openapi.grid.ui.AddColumnDialog;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.ui.Messages;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.GENERATION_ERROR_MESSAGE;
import static com.intellij.openapi.grid.constant.CsvTableUiConstant.GENERATION_ERROR_TITLE;
import static com.intellij.openapi.grid.contextMenu.ContextMenuAction.*;
import static com.intellij.openapi.grid.contextMenu.ContextMenuAction.REMOVE_ROW;
import static com.intellij.openapi.grid.util.ActionDataUtil.fetchMenuDataForColumnAdding;

public class ContextMenuCreator {

  private ContextMenuCreator() { }

  public static void configureContextMenu(CustomJBTable uiTable, MouseEvent e, int column, int row) {
    JPopupMenu contextMenu = new JPopupMenu();
    List.of(ADD_COLUMN, REMOVE_COLUMN).forEach(action -> addContextAction(uiTable, action, contextMenu, column, row));
    contextMenu.addSeparator();
    List.of(ADD_ROW, REMOVE_ROW).forEach(action -> addContextAction(uiTable, action, contextMenu, column, row));
    contextMenu.show(e.getComponent(), e.getX(), e.getY());
  }

  private static void addContextAction(CustomJBTable uiTable,
                                       ContextMenuAction action,
                                       JPopupMenu contextMenu,
                                       int column,
                                       int row) {
    JMenuItem item = new JMenuItem(action.getLabel());
    item.setIcon(action.getIcon());
    styleMenuItem(item);
    item.addActionListener(e -> {
      MenuDataHolder selectedCellData = new MenuDataHolder(column, row);
      switch (action) {
        case ADD_COLUMN -> TableActionExecutor.executeColumnAdding(uiTable, column, row, e);
        case REMOVE_ROW -> TableActionExecutor.executeRowRemoval(uiTable, e);
        case REMOVE_COLUMN -> TableActionExecutor.executeColumnRemoval(uiTable, selectedCellData, e);
        case ADD_ROW ->  TableActionExecutor.executeRowAdding(uiTable, selectedCellData, e);
      }
      uiTable.flushChanges();
    });
    contextMenu.add(item);
  }

  private static void styleMenuItem(JMenuItem item) {
    item.setFont(new Font("Arial", Font.PLAIN, 12));
    item.setBackground(new Color(45, 45, 45));
    item.setForeground(Color.WHITE);
    item.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    item.addMouseListener(new MouseAdapter() {
      public void mouseEntered(MouseEvent evt) {
        item.setBackground(new Color(70, 70, 70));
      }

      public void mouseExited(MouseEvent evt) {
        item.setBackground(new Color(45, 45, 45));
      }
    });
    item.setMnemonic(item.getText().charAt(0));
  }
}
