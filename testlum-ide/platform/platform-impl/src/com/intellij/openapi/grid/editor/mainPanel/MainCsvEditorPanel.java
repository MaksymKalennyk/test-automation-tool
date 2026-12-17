// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.mainPanel;

import com.intellij.openapi.actionSystem.ActionToolbar;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.awt.*;

import static com.intellij.openapi.grid.editor.mainPanel.TableToolBarCreator.createToolbar;

public class MainCsvEditorPanel extends JPanel {

  public MainCsvEditorPanel(CustomJBTable uiTable) {
    super(new BorderLayout());
    ActionToolbar actionToolbar = createToolbar(uiTable, this);
    JComponent toolbarComponent = actionToolbar.getComponent();
    add(toolbarComponent, BorderLayout.NORTH);

    JBScrollPane scrollPanel = new JBScrollPane(uiTable);
    scrollPanel.setRowHeaderView(createRowHeader(uiTable));
    add(scrollPanel, BorderLayout.CENTER);
  }

  private JList<String> createRowHeader(JTable table) {
    JList<String> rowHeader = getCompleteRowHeader(table);
    rowHeader.addListSelectionListener(selectEvent -> {
      if (!selectEvent.getValueIsAdjusting()) {
        syncSelectedRowToTable(rowHeader.getSelectedIndex(), table);
      }
    });

    table.getSelectionModel().addListSelectionListener(selectEvent -> {
      if (!selectEvent.getValueIsAdjusting()) {
        syncSelectedTableToRow(table.getSelectedRow(), rowHeader);
      }
    });
    return rowHeader;
  }

  private static JList<String> getCompleteRowHeader(JTable table) {
    ListModel<String> model = new AbstractListModel<>() {
      @Override
      public int getSize() {
        return table.getRowCount();
      }

      @Override
      public String getElementAt(int index) {
        return String.valueOf(index + 1);
      }
    };

    JList<String> rowHeader = new JList<>(model);
    rowHeader.setFixedCellWidth(40);
    rowHeader.setFixedCellHeight(28);
    rowHeader.setCellRenderer(new RowHeaderRenderer(table));
    rowHeader.setForeground(JBColor.WHITE);
    rowHeader.setBorder(BorderFactory.createEmptyBorder());
    rowHeader.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    return rowHeader;
  }

  private void syncSelectedRowToTable(int index, JTable table) {
    if (index >= 0) {
      table.getSelectionModel().setSelectionInterval(index, index);
    } else {
      table.clearSelection();
    }
  }

  private void syncSelectedTableToRow(int index, JList<String> rowHeader) {
    if (index >= 0) {
      rowHeader.setSelectedIndex(index);
    } else {
      rowHeader.clearSelection();
    }
  }

  private static class RowHeaderRenderer extends JLabel implements ListCellRenderer<String> {

    private static final Color BORDER_COLOR = new Color(80, 80, 80);
    private static final Color SELECTED_ROW_COLOR = new Color(100, 150, 200);

    private RowHeaderRenderer(JTable table) {
      setHorizontalAlignment(CENTER);
      setOpaque(true);
      setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER_COLOR));
      setFont(table.getTableHeader().getFont().deriveFont(Font.PLAIN, 12f));
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends String> list,
                                                  String value,
                                                  int index,
                                                  boolean isSelected,
                                                  boolean cellHasFocus) {
      setText(value);
      if (isSelected) {
        setBackground(SELECTED_ROW_COLOR);
        setForeground(Color.LIGHT_GRAY);
      } else {
        setBackground(UIConstant.Colors.SECONDARY_BACKGROUND_COLOR);
        setForeground(Color.LIGHT_GRAY);
      }
      return this;
    }
  }
}
