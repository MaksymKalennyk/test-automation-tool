// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigDialogUtil;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.grid.ui.AddColumnDialog;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.grid.util.ErrorBallonUtil;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;

import javax.swing.JLabel;
import java.awt.Component;
import java.awt.event.ActionEvent;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.GENERATION_ERROR_MESSAGE;
import static com.intellij.openapi.grid.constant.CsvTableUiConstant.GENERATION_ERROR_TITLE;
import static com.intellij.openapi.grid.contextMenu.ContextMenuAction.*;
import static com.intellij.openapi.grid.util.ActionDataUtil.fetchMenuDataForColumnAdding;

/**
 * Centralized executor for table actions (add/remove rows and columns).
 */
public class TableActionExecutor {

  private TableActionExecutor() { }

  /**
   * Adds a new row at the end of the table.
   *
   * @param uiTable the table to add a row to
   */
  public static void executeRowAdding(CustomJBTable uiTable, MenuDataHolder newColumnData, ActionEvent event) {
    if (uiTable.getColumnCount() == 0) {
      ErrorBallonUtil.createNothWestErrorBalloon(uiTable, "Create a column to add a row", 2000, Balloon.Position.atLeft);
      return;
    }
    ContextMenuActionsMap.getContextMenuAction(ADD_ROW)
      .processEvent(uiTable, event, newColumnData);
  }

  /**
   * Shows dialog and adds a new column at the specified position.
   *
   * @param uiTable        the table to add a column to
   * @param insertPosition the position where to insert the new column
   * @param row
   * @return true if column was added, false if dialog was cancelled or error occurred
   */
  public static boolean executeColumnAdding(CustomJBTable uiTable, int insertPosition, int row, ActionEvent actionEvent) {
    AddColumnDialog dialog = new AddColumnDialog(uiTable, insertPosition + 1);
    if (dialog.showAndGet()) {
      try {
        MenuDataHolder newColumnData = fetchMenuDataForColumnAdding(dialog, uiTable, insertPosition, row);
        ContextMenuActionsMap.getContextMenuAction(ADD_COLUMN).processEvent(uiTable, actionEvent, newColumnData);
        return true;
      }
      catch (Exception e) {
        Messages.showErrorDialog(GENERATION_ERROR_MESSAGE, GENERATION_ERROR_TITLE);
        return false;
      }
    }
    return false;
  }

  /**
   * Shows confirmation dialog and removes the last column.
   *
   * @param uiTable the table to remove a column from
   * @param e
   * @return true if column was removed, false if dialog was cancelled
   */
  public static boolean executeColumnRemoval(CustomJBTable uiTable, MenuDataHolder selectedCellData, ActionEvent actionEvent) {
    if (uiTable.getColumnCount() == 0) {
      ErrorBallonUtil.createNothWestErrorBalloon(uiTable, "Create a column to remove", 2000, Balloon.Position.atLeft);
      return false;
    }
    uiTable.stopEditing();
    boolean dialogResult = showRemovalConfirmationDialog(false);
    if (dialogResult) {
      ContextMenuActionsMap.getContextMenuAction(REMOVE_COLUMN)
        .processEvent(uiTable, actionEvent, new MenuDataHolder(selectedCellData.getColumn(), selectedCellData.getRow()));
      return true;
    }
    return false;
  }

  /**
   * Shows confirmation dialog and removes the selected row.
   *
   * @param uiTable the table to remove a row from
   * @return true if row was removed, false if dialog was cancelled or no row selected
   */
  public static boolean executeRowRemoval(CustomJBTable uiTable, ActionEvent actionEvent) {
    if (uiTable.getRowCount() == 0) {
      ErrorBallonUtil.createNothWestErrorBalloon(uiTable, "Create a row to remove", 2000, Balloon.Position.atLeft);
      return false;
    }
    uiTable.stopEditing();
    int selectedRow = uiTable.getSelectedRow();
    if (selectedRow >= 0) {
      boolean dialogResult = showRemovalConfirmationDialog(true);
      if (dialogResult) {
        ContextMenuActionsMap.getContextMenuAction(REMOVE_ROW)
          .processEvent(uiTable, actionEvent, new MenuDataHolder(uiTable.getColumnCount() - 1, selectedRow));
        return true;
      } else {
        return false;
      }
    } else {
      ErrorBallonUtil.createNothWestErrorBalloon(uiTable, "Please, select row firstly", 2000, Balloon.Position.atLeft);
    }
    return false;
  }

  public static boolean showRemovalConfirmationDialog(boolean isRow) {
    CustomEditorDialog dialog = new CustomEditorDialog(
      ActiveProjectHolder.getActiveProject(),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.submit"),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.cancel"),
      isRow ? TestlumConfigurationUiLabelsBundle.message("csv.dialog.remove.row.title")
            : TestlumConfigurationUiLabelsBundle.message("csv.dialog.remove.column.title"),
      createRemoveColumnOrRowPanel(isRow)
    );
    return dialog.showAndGet();
  }

  private static JBPanel<?> createRemoveColumnOrRowPanel(boolean isRow) {
    JLabel title = GlobalConfigDialogUtil.styledLabel(
      isRow ? TestlumConfigurationUiLabelsBundle.message("csv.dialog.remove.row.title")
            : TestlumConfigurationUiLabelsBundle.message("csv.dialog.remove.column.title"), 20f, true);
    JLabel warning = new JBLabel(isRow ? TestlumConfigurationUiLabelsBundle.message("csv.dialog.remove.row.subtitle")
                                       : TestlumConfigurationUiLabelsBundle.message("csv.dialog.remove.column.subtitle"));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    warning.setAlignmentX(Component.CENTER_ALIGNMENT);
    return GlobalConfigDialogUtil.composeRemovePanel(title, warning);
  }
}