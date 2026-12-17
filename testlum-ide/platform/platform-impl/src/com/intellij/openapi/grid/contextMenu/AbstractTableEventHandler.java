// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.grid.util.ErrorBallonUtil;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public abstract class AbstractTableEventHandler {

  public void processEvent(CustomJBTable table, ActionEvent actionEvent, MenuDataHolder dataHolder) {
    stopCellEditingIfAny(table);
    handle(table, actionEvent, dataHolder);
    table.setTableModified(true);
    updateMainComponent(table);
  }

  protected abstract void handle(CustomJBTable table, ActionEvent event, MenuDataHolder dataHolder);

  private static void stopCellEditingIfAny(CustomJBTable table) {
    if (table.isEditing()) {
      table.getCellEditor().stopCellEditing();
    }
  }

  private static void updateMainComponent(CustomJBTable table) {
    table.applyTableStyles();
    JBScrollPane mainContainer = (JBScrollPane)SwingUtilities.getAncestorOfClass(JBScrollPane.class, table);
    boolean isTableEmpty = table.getCsvTable().getCsvData().isEmpty();
    JViewport rowHeaderViewport = mainContainer.getRowHeader();
    Component rowHeader = rowHeaderViewport.getView();
    if (rowHeader instanceof JList<?> listHeader) {
      listHeader.clearSelection();
    }
    rowHeaderViewport.setVisible(!isTableEmpty);
    rowHeaderViewport.revalidate();
    rowHeaderViewport.repaint();
    mainContainer.revalidate();
    mainContainer.repaint();
  }
}
