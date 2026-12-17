// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.ui;

import com.intellij.openapi.grid.editor.CsvPreviewFileEditor;
import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.entity.CsvTable;
import com.intellij.openapi.grid.state.CsvColumnsStateService;
import com.intellij.openapi.grid.ui.tableRenderer.CustomHeaderRenderer;
import com.intellij.openapi.grid.ui.tableRenderer.StripeTableCellRenderer;
import com.intellij.openapi.grid.util.CsvFieldsUtil;
import com.intellij.openapi.grid.util.CsvTableBundle;
import com.intellij.openapi.grid.util.CustomJBTableUtils;
import com.intellij.openapi.ui.Messages;
import com.intellij.ui.table.JBTable;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.*;
import static com.intellij.openapi.grid.contextMenu.ContextMenuCreator.configureContextMenu;
import static com.intellij.openapi.grid.ui.listener.TableListeners.getContextMenuListener;
import static com.intellij.openapi.grid.ui.listener.TableListeners.getModelChangeListener;

public class CustomJBTable extends JBTable {

  private final CsvTable csvTable;
  private final CsvPreviewFileEditor csvPreviewFileEditor;
  private final CsvColumnsStateService csvColumnsStateService;
  private JTableHeader header;
  private JTextField headerEditor;
  private int hoveredRow = -1;
  private boolean isTableModified = false;
  private boolean isInitialized = false;

  public CustomJBTable(TableModel model, CsvTable csvTable, CsvPreviewFileEditor fileEditor) {
    super(model);
    this.csvTable = csvTable;
    this.csvPreviewFileEditor = fileEditor;
    this.csvColumnsStateService = fileEditor.getProject().getService(CsvColumnsStateService.class);
    setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    putClientProperty(FILE_PATH_PROPERTY_KEY, fileEditor.getFile().getPath());
    applyTableStyles();
    setDefaultRenderer(Object.class, new StripeTableCellRenderer(this));
    initHeaderEditing();
    attachTableListeners();
  }

  private void attachTableListeners() {
    attachMouseMotionListeners();
    attachSwitchModifiedStateOnChangeListener();
    addMouseListener(getContextMenuListener(this));
    getColumnModel().addColumnModelListener(getModelChangeListener(this));
  }

  public void applyTableStyles() {
    setRowHeight(BODY_ROW_HEIGHT);
    setShowGrid(true);
    setIntercellSpacing(new Dimension(0, 0));
    setFillsViewportHeight(true);

    JTableHeader header = getTableHeader();
    header.setPreferredSize(new Dimension(header.getWidth(), HEADER_HEIGHT));
    header.setDefaultRenderer(new CustomHeaderRenderer(header));
    header.setReorderingAllowed(false);
  }

  private void attachMouseMotionListeners() {
    addMouseMotionListener(new MouseInputAdapter() {
      @Override
      public void mouseMoved(MouseEvent e) {
        int row = rowAtPoint(e.getPoint());
        if (row != hoveredRow) {
          hoveredRow = row;
          repaint();
        }
      }
    });
    addMouseListener(new MouseInputAdapter() {
      @Override
      public void mouseExited(MouseEvent e) {
        hoveredRow = -1;
        repaint();
      }
    });
  }

  private void attachSwitchModifiedStateOnChangeListener() {
    getModel().addTableModelListener(e -> {
      if (e.getType() == TableModelEvent.UPDATE) {
        this.isTableModified = true;
        flushChanges();
      }
    });
  }

  private void initHeaderEditing() {
    header = getTableHeader();
    headerEditor = new JTextField();
    headerEditor.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    headerEditor.setFont(header.getFont());

    CustomJBTable uiTable = this;
    header.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (!SwingUtilities.isRightMouseButton(e)) {
          int col = columnAtPoint(e.getPoint());
          if (col >= 0) {
            startHeaderEditing(col);
          }
        } else {
          int column = columnAtPoint(e.getPoint());
          configureContextMenu(uiTable, e, column, -1);
        }
      }
    });
    headerEditor.addActionListener(e -> stopHeaderEditing());
    headerEditor.addFocusListener(new FocusAdapter() {
      @Override
      public void focusLost(FocusEvent e) {
        stopHeaderEditing();
      }
    });
  }

  private void startHeaderEditing(int col) {
    if (isEditing()) {
      getCellEditor().stopCellEditing();
    }
    if (editingColumn != -1) {
      stopHeaderEditing();
    }
    editingColumn = col;
    Rectangle rect = header.getHeaderRect(col);
    headerEditor.setText(getColumnModel().getColumn(col).getHeaderValue().toString());
    headerEditor.setBounds(rect);
    header.add(headerEditor);
    headerEditor.requestFocusInWindow();
    headerEditor.selectAll();
  }

  private void stopHeaderEditing() {
    if (editingColumn == -1) {
      return;
    }
    int columnToEdit = editingColumn;
    editingColumn = -1;
    String oldName = getColumnModel().getColumn(columnToEdit).getHeaderValue().toString();
    String newName = headerEditor.getText();
    List<CsvCell> headersList = csvTable.getCsvData().get(0);
    if (!oldName.equals(newName)) {
      if (CustomJBTableUtils.isColumnNameNotUniqueAcrossExisting(headersList, newName)) {
        CustomJBTableUtils.handleHeaderValueRename(this, columnToEdit, oldName, headersList, getColumnModel());
        Messages.showErrorDialog(header, CsvTableBundle.message("label.generator.unique.error"), "Validation Error");
      } else {
        csvColumnsStateService.migrateColumnWidthOnRename(oldName, newName, csvPreviewFileEditor.getFile().getName());
        CustomJBTableUtils.handleHeaderValueRename(this, columnToEdit, newName, headersList, getColumnModel());
      }
    }
    header.remove(headerEditor);
    header.revalidate();
    header.repaint();
  }

  public void stopEditing() {
    if (isEditing()) {
      getCellEditor().stopCellEditing();
    }
    stopHeaderEditing();
  }

  public CsvTable getCsvTable() {
    return csvTable;
  }

  public void flushChanges(){
    csvPreviewFileEditor.writeToCsvFile();
  }

  @Override
  public void setShowHorizontalLines(boolean v) {
    if (v) {
      setIntercellSpacing(new Dimension(getIntercellSpacing().width, 1));
    }
    super.setShowHorizontalLines(v);
  }

  @Override
  public void setShowVerticalLines(boolean showVerticalLines) {
    if (showVerticalLines) {
      setIntercellSpacing(new Dimension(1, getIntercellSpacing().height));
    }
    super.setShowVerticalLines(showVerticalLines);
  }

  @Override
  public void setStriped(boolean striped) {
    super.setStriped(striped);
    if (striped) {
      setShowHorizontalLines(false);
      setShowVerticalLines(true);
    }
  }

  @Override
  public void addNotify() {
    super.addNotify();
    setAutoResizeMode(AUTO_RESIZE_OFF);
    getTableHeader().setResizingAllowed(true);
    Map<String, Integer> savedPreferredColumnSized = loadColumnWidthFromState();
    for (int i = 0; i < getColumnModel().getColumnCount(); i++) {
      CsvFieldsUtil.setColumnDefaultWidthFromResizeState(i, this, savedPreferredColumnSized);
    }
    isInitialized = true;
  }

  public void saveColumnWidthToState() {
    int columns = getColumnModel().getColumnCount();
    for (int i = 0; i < columns; i++) {
      String columnName = getColumnName(i);
      if (columnName == null) {
        continue;
      }
      int width = getColumnModel().getColumn(i).getWidth();
      csvColumnsStateService.putColumnWidth(csvPreviewFileEditor.getFile().getName(), columnName, width);
    }
  }

  public Map<String, Integer> loadColumnWidthFromState() {
    Map<String, Integer> entries = csvColumnsStateService.getColumnWidthEntries(csvPreviewFileEditor.getFile().getName());
    if (entries == null) {
      return Collections.emptyMap();
    }
    Map<String, Integer> columnKeyToWidth = new LinkedHashMap<>();
    for (int i = 0; i < getColumnModel().getColumnCount(); i++) {
      String columnName = getColumnName(i);
      if (columnName == null) {
        continue;
      }
      Integer width = entries.get(columnName);
      if (width == null) {
        width = BODY_ROW_WIDTH;
      }
      columnKeyToWidth.put(columnName, width);
    }
    return columnKeyToWidth;
  }

  public void removeColumnWidthEntry(final String columnName) {
    csvColumnsStateService.removeColumnWidth(csvPreviewFileEditor.getFile().getName(), columnName);
  }

  public int getHoveredRow() {
    return this.hoveredRow;
  }

  public boolean isTableModified() {
    return this.isTableModified;
  }

  public void setTableModified(boolean tableModified) {
    this.isTableModified = tableModified;
  }

  public boolean isInitialized() {
    return this.isInitialized;
  }

  public CsvPreviewFileEditor getCsvFileEditor() {
    return csvPreviewFileEditor;
  }
}
