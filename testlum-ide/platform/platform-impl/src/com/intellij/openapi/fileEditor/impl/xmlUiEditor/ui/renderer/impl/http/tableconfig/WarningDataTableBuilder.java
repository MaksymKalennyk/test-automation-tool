// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class WarningDataTableBuilder {

  private static final String WARNINGS_TABLE_HEADER = "Warnings";

  public static JBTable createWarningTable(List<Node> dataItems, Element parentNode, XmlPreviewFileEditor fileEditor) {
    JBTable warningTable = new JBTable();
    warningTable.setShowGrid(true);
    List<Node> tableItems = new ArrayList<>(dataItems);
    DefaultTableModel tableModel = setupTableData(tableItems);
    tableModel.addTableModelListener(e -> {
      handleWarningNodeInsertion(parentNode, fileEditor, e, tableItems, tableModel);
    });
    setupTableDataListeners(warningTable, tableModel);
    setupWindowFocusLostListener(warningTable);
    return warningTable;
  }

  private static void handleWarningNodeInsertion(Element parentNode,
                                XmlPreviewFileEditor fileEditor,
                                TableModelEvent e,
                                List<Node> tableItems,
                                DefaultTableModel tableModel) {
    int row = e.getFirstRow();
    boolean isNewRow = row >= tableItems.size();
    boolean isRemoving = e.getType() == TableModelEvent.DELETE;
    Element dataNode;
    if (isRemoving) return;
    String warningName = (String)tableModel.getValueAt(row, 0);
    dataNode = fileEditor.getDOMDocument().createElement(TestlumNodeNamesBundle.message("node.warning"));
    if (isNewRow) {
      handleInsertion(dataNode, parentNode, tableItems);
    } else {
      dataNode = (Element)tableItems.get(row);
      if (warningName == null || warningName.isEmpty()) {
        parentNode.removeChild(dataNode);
      }
    }
    dataNode.setAttribute(TestlumAttributeNamesBundle.message("attribute.name"), warningName);
  }

  private static DefaultTableModel setupTableData(List<Node> tableItems) {
    DefaultTableModel tableModel = new DefaultTableModel(new Object[]{WARNINGS_TABLE_HEADER}, 0);
    tableItems.forEach(tableData -> tableModel.addRow(new Object[]{
      XMLUtil.getNodeAttributeValue(tableData, TestlumAttributeNamesBundle.message("attribute.name"))
    }));
    tableModel.addRow(new Object[]{""});
    return tableModel;
  }

  private static void handleInsertion(Element nodeToInsert, Element parentNode, List<Node> tableItems) {
    List<Node> existingWarnings = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.warning"), parentNode, false);
    Node lastWarning = existingWarnings.isEmpty() ? null : existingWarnings.get(existingWarnings.size() - 1);
    if (lastWarning != null) {
      XMLUtil.insertAfter(parentNode, lastWarning, nodeToInsert);
    } else {
      List<Node> existingHeaders = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.header"), parentNode, false);
      Node lastHeader = existingHeaders.isEmpty() ? XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.response"), parentNode, false)
                                                  : existingHeaders.get(existingHeaders.size() - 1);
      XMLUtil.insertAfter(parentNode, lastHeader, nodeToInsert);
    }
    tableItems.add(nodeToInsert);
  }

  private static void setupTableDataListeners(JBTable dataTable, DefaultTableModel model) {
    dataTable.setModel(model);
    dataTable.setDefaultRenderer(Object.class, (table, value, isSelected, hasFocus, row, column) ->
      new JTextField(value != null ? value.toString() : "")
    );
    model.addTableModelListener(e -> {
      if (e.getType() != TableModelEvent.INSERT &&
          e.getLastRow() == ((DefaultTableModel)e.getSource()).getRowCount() - 1) {
        String changedValue = (String)((DefaultTableModel)e.getSource()).getValueAt(e.getLastRow(), e.getColumn());
        if (!changedValue.isEmpty()) {
          ((DefaultTableModel)e.getSource()).addRow(new Object[]{""});
        }
      }
    });
  }

  private static void setupWindowFocusLostListener(JBTable warningTable) {
    SwingUtilities.invokeLater(() -> {
      Window window = SwingUtilities.getWindowAncestor(warningTable);
      if (window != null) {
        window.addWindowFocusListener(new WindowAdapter() {
          @Override
          public void windowLostFocus(WindowEvent e) {
            if (warningTable.isEditing()) {
              warningTable.getCellEditor().stopCellEditing();
            }
          }
        });
      }
    });
  }
}
