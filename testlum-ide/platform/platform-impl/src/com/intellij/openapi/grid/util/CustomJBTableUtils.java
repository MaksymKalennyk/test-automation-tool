// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.util;

import com.intellij.openapi.fileEditor.impl.shared.references.VariableRenameService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.grid.editor.event.CsvColumnRenamedListener;
import com.intellij.openapi.grid.editor.listener.VariationColumnNameTracker;
import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.containers.ContainerUtil;
import org.apache.commons.lang3.StringUtils;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.util.List;
import java.util.Optional;
import java.util.Vector;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.FILE_PATH_PROPERTY_KEY;
import static com.intellij.openapi.grid.util.CsvUtils.escapeCsvValue;

public class CustomJBTableUtils {

  private CustomJBTableUtils() {}

  public static boolean isColumnNameNotUniqueAcrossExisting(List<CsvCell> headersList, String renamingColumnName) {
    return ContainerUtil.exists(headersList, headerCell -> headerCell.getValue().equals(renamingColumnName));
  }

  public static void handleHeaderValueRename(CustomJBTable table,
                                             int columnToEdit,
                                             String headerValue,
                                             List<CsvCell> cells,
                                             TableColumnModel model){
    String oldHeaderValue = (String)model.getColumn(columnToEdit).getHeaderValue();

    model.getColumn(columnToEdit).setHeaderValue(headerValue);
    cells.get(columnToEdit).setValue(escapeCsvValue(headerValue));

    updateTableModel(table, model);

    CsvMetadataUtil.handleColumnRenaming(table, columnToEdit, headerValue);

    VirtualFile csvFile = table.getCsvFileEditor().getFile();
    VariationColumnNameTracker tracker =
      VariationColumnNameTracker.getInstance(ActiveProjectHolder.getActiveProject());
    if (StringUtils.isBlank(headerValue)) {
      rememberClearedColumnName(tracker, csvFile, columnToEdit, oldHeaderValue);
    } else {
      renameFromLastKnownColumnName(tracker, csvFile, columnToEdit, oldHeaderValue, headerValue);
    }
    table.setTableModified(true);
    table.flushChanges();
    publishColumnRenamedEvent(table);
  }

  private static void publishColumnRenamedEvent(CustomJBTable table) {
    ActiveProjectHolder.getActiveProject().getMessageBus()
      .syncPublisher(CsvColumnRenamedListener.TOPIC).columnRenamed(table.getCsvFileEditor().getFile());
  }

  private static void rememberClearedColumnName(final VariationColumnNameTracker tracker,
                                                final VirtualFile csvFile,
                                                final int columnToEdit,
                                                final String headerValue) {
    if (StringUtils.isNotBlank(headerValue)) {
      tracker.rememberClearedName(csvFile, columnToEdit, headerValue);
    }
  }

  private static void renameFromLastKnownColumnName(final VariationColumnNameTracker tracker,
                                                    final VirtualFile csvFile,
                                                    final int columnToEdit,
                                                    final String oldHeaderValue,
                                                    final String newHeaderValue) {
    String savedOldName = StringUtils.isNotBlank(oldHeaderValue)
                          ? oldHeaderValue
                          : tracker.pollLastKnownName(csvFile, columnToEdit).orElse(null);
    if (savedOldName != null && !savedOldName.equals(newHeaderValue)) {
      VariableRenameService.getInstance(ActiveProjectHolder.getActiveProject())
        .renameVariationUsages(savedOldName, newHeaderValue, csvFile);
    }
  }

  public static Optional<String> getFileNameFromCsvFilePath(CustomJBTable uiTable) {
    String filePathFromTable = getFilePathFromTable(uiTable);
    if (filePathFromTable == null) {
      return Optional.empty();
    }
    int positionAfterLastSlash = getFilePathFromTable(uiTable).lastIndexOf("/") + 1;
    return Optional.of(filePathFromTable.substring(positionAfterLastSlash));
  }

  public static String getFilePathFromTable(CustomJBTable uiTable) {
    Object property = uiTable.getClientProperty(FILE_PATH_PROPERTY_KEY);
    return property instanceof String strProperty ? strProperty : null;
  }

  private static void updateTableModel(CustomJBTable table, TableColumnModel model) {
    DefaultTableModel tableModel = (DefaultTableModel) table.getModel();
    Vector<String> columnIdentifiers = new Vector<>();
    for (int i = 0; i < tableModel.getColumnCount(); i++) {
      columnIdentifiers.add(model.getColumn(i).getHeaderValue().toString());
    }
    tableModel.setColumnIdentifiers(columnIdentifiers);
  }
}
