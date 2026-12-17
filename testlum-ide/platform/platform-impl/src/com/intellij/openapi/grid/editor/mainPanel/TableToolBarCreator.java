// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.mainPanel;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.ActionToolbar;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DefaultActionGroup;
import com.intellij.openapi.grid.contextMenu.MenuDataHolder;
import com.intellij.openapi.grid.contextMenu.TableActionExecutor;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.project.DumbAwareAction;
import org.jetbrains.annotations.NotNull;

public class TableToolBarCreator {

  private TableToolBarCreator() { }

  public static ActionToolbar createToolbar(CustomJBTable uiTable, MainCsvEditorPanel mainPanel) {
    DefaultActionGroup group = new DefaultActionGroup();
    addNewRowAction(uiTable, mainPanel, group);
    addRemoveRowAction(uiTable, mainPanel, group);
    group.addSeparator();
    addNewColumnAction(uiTable, mainPanel, group);
    addRemoveColumnAction(uiTable, mainPanel, group);
    ActionToolbar toolbar = ActionManager.getInstance().createActionToolbar("CsvToolbar", group, true);
    toolbar.setTargetComponent(uiTable);
    return toolbar;
  }

  private static void addNewRowAction(CustomJBTable uiTable, MainCsvEditorPanel mainPanel, DefaultActionGroup group) {
    group.add(new DumbAwareAction("Add New Row", "Add new row", AllIcons.Testlum.Icons.Line_row_add) {
      @Override
      public void actionPerformed(@NotNull AnActionEvent e) {
        TableActionExecutor.executeRowAdding(uiTable,
                                             new MenuDataHolder(uiTable.getColumnCount() - 1, uiTable.getRowCount() - 1),
                                             null);


        updateMainPanelUi(mainPanel);
        uiTable.flushChanges();
      }
    });
  }

  private static void addRemoveRowAction(CustomJBTable uiTable, MainCsvEditorPanel mainPanel, DefaultActionGroup group) {
    group.add(new DumbAwareAction("Remove Selected Row", "Remove selected row", AllIcons.Testlum.Icons.Line_row_remove) {
      @Override
      public void actionPerformed(@NotNull AnActionEvent e) {
        if (!TableActionExecutor.executeRowRemoval(uiTable, null)) {
          return;
        }
        updateMainPanelUi(mainPanel);
        uiTable.flushChanges();
      }
    });
  }

  private static void addNewColumnAction(CustomJBTable uiTable, MainCsvEditorPanel mainPanel, DefaultActionGroup group) {
    group.add(new DumbAwareAction("Add New Column", "Add new column", AllIcons.Testlum.Icons.Column_add_line) {
      @Override
      public void actionPerformed(@NotNull AnActionEvent e) {
        if (!TableActionExecutor.executeColumnAdding(uiTable,
                                                     uiTable.getColumnCount() - 1,
                                                     uiTable.getRowCount() - 1,
                                                     null)) {
          return;
        }
        updateMainPanelUi(mainPanel);
        uiTable.flushChanges();
      }
    });
  }

  private static void addRemoveColumnAction(CustomJBTable uiTable, MainCsvEditorPanel mainPanel, DefaultActionGroup group) {
    group.add(new DumbAwareAction("Remove Last Column", "Remove last column", AllIcons.Testlum.Icons.Column_remove_line) {
      @Override
      public void actionPerformed(@NotNull AnActionEvent e) {
        MenuDataHolder selectedCellData = new MenuDataHolder(uiTable.getColumnCount() - 1, uiTable.getRowCount() - 1);
        if (!TableActionExecutor.executeColumnRemoval(uiTable, selectedCellData, null)) {
          return;
        }
        updateMainPanelUi(mainPanel);
        uiTable.flushChanges();
      }
    });
  }

  public static void updateMainPanelUi(MainCsvEditorPanel mainPanel) {
    mainPanel.revalidate();
    mainPanel.repaint();
  }
}
