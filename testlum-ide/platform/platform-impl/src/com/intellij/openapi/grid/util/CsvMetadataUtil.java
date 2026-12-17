// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.csv.CsvMetadataWriter;
import com.intellij.openapi.grid.contextMenu.MenuDataHolder;
import com.intellij.openapi.grid.generator.GenerationType;
import com.intellij.openapi.grid.ui.ColumnContextData;
import com.intellij.openapi.grid.ui.CustomJBTable;

import java.util.Optional;
import java.util.function.BiConsumer;

public class CsvMetadataUtil {

  private CsvMetadataUtil() {}

  public static void handleNewColumnAdding(CustomJBTable uiTable, MenuDataHolder newColumnData) {
    executeCsvMetadataWriterAction((writer, path) -> writer
      .processColumnAdding(path, newColumnData.getColumn(), null, false), uiTable);
  }

  public static void handleNewColumnAddingWithGeneration(MenuDataHolder menuDataHolder,
                                                         GenerationType generationType,
                                                         ColumnContextData columnContextData,
                                                         CustomJBTable uiTable) {
    executeCsvMetadataWriterAction((writer, path) -> writer
      .processColumnAddingWithGenerationData(path, menuDataHolder, columnContextData, generationType.getUiLabel()), uiTable);
  }

  public static void handleColumnRenaming(CustomJBTable uiTable, int columnIdx, String newName) {
    executeCsvMetadataWriterAction((writer, path) -> writer
      .processColumnNameChanging(path, columnIdx, newName), uiTable);
  }

  public static void handleColumnRemoving(CustomJBTable uiTable, int columnIdx) {
    executeCsvMetadataWriterAction((writer, path) -> writer.processColumnRemoving(path, columnIdx), uiTable);
  }

  private static void executeCsvMetadataWriterAction(BiConsumer<CsvMetadataWriter, String> action, CustomJBTable uiTable) {
    CsvMetadataWriter csvMetadataWriter = getMetadataWriter();
    if (csvMetadataWriter != null) {
      Optional.ofNullable(CustomJBTableUtils.getFilePathFromTable(uiTable)).ifPresent(filePath -> action.accept(csvMetadataWriter, filePath));
    }
  }

  public static void executeCsvMetadataWriterAction(BiConsumer<CsvMetadataWriter, String> action, String filePath) {
    CsvMetadataWriter csvMetadataWriter = getMetadataWriter();
    if (csvMetadataWriter != null) {
      action.accept(csvMetadataWriter, filePath);
    }
  }

  public static CsvMetadataWriter getMetadataWriter() {
    return ActiveProjectHolder.getActiveProject().getService(CsvMetadataWriter.class);
  }
}
