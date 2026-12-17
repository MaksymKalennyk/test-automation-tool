// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.listener;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Tracks the last known column names for variations in CSV files.
 */
@Service(Service.Level.PROJECT)
public final class VariationColumnNameTracker {

  private final Map<ColumnKey, String> lastKnownNames = new HashMap<>();

  public static VariationColumnNameTracker getInstance(Project project) {
    return project.getService(VariationColumnNameTracker.class);
  }

  /**
   * Called when a column header gets cleared: remember what it was before.
   */
  public void rememberClearedName(VirtualFile csvFile, int columnIndex, String lastKnownName) {
    if (lastKnownName != null && !lastKnownName.isBlank()) {
      lastKnownNames.put(new ColumnKey(csvFile.getPath(), columnIndex), lastKnownName);
    }
  }

  /**
   * Returns and removes the remembered name for the column
   */
  public Optional<String> pollLastKnownName(final VirtualFile csvFile, final int columnIndex) {
    String csvFilePath = csvFile.getPath();
    Optional<Map.Entry<ColumnKey, String>> entry = lastKnownNames.entrySet().stream()
      .filter(e -> e.getKey().getCsvFilePath().equals(csvFilePath) && e.getKey().getColumnIndex() == columnIndex)
      .findAny();
    entry.ifPresent(e -> lastKnownNames.remove(e.getKey()));
    return entry.map(Map.Entry::getValue);
  }

  /**
   * Keeps keys consistent when a column is deleted.
   */
  public void onColumnDeleted(final VirtualFile csvFile, final int deletedIndex) {
    String csvFilePath = csvFile.getPath();
    Map<ColumnKey, String> shiftedColumns = new HashMap<>();
    lastKnownNames.entrySet().removeIf(e -> {
      ColumnKey key = e.getKey();
      if (!key.getCsvFilePath().equals(csvFilePath)) {
        return false;
      }
      if (key.getColumnIndex() == deletedIndex) {
        return true;
      }
      if (key.getColumnIndex() > deletedIndex) {
        shiftedColumns.put(new ColumnKey(csvFilePath, key.getColumnIndex() - 1), e.getValue());
        return true;
      }
      return false;
    });
    lastKnownNames.putAll(shiftedColumns);
  }

  /**
   * Keeps keys consistent when a new column is inserted by shifting to the right.
   */
  public void onColumnInserted(final VirtualFile csvFile, final int insertedIndex) {
    String csvFilePath = csvFile.getPath();
    Map<ColumnKey, String> shiftedColumns = new HashMap<>();
    lastKnownNames.entrySet().removeIf(e -> {
      ColumnKey key = e.getKey();
      if (key.getCsvFilePath().equals(csvFilePath) && key.getColumnIndex() >= insertedIndex) {
        shiftedColumns.put(new ColumnKey(csvFilePath, key.getColumnIndex() + 1), e.getValue());
        return true;
      }
      return false;
    });
    lastKnownNames.putAll(shiftedColumns);
  }

  public void onFileCleared(final VirtualFile csvFile) {
    String path = csvFile.getPath();
    findEntityByCsvFile(path)
      .ifPresent(e -> lastKnownNames.remove(e.getKey()));
  }

  public void onFileRenamed(final VirtualFile csvFile, final String newFilePath) {
    String path = csvFile.getPath();
    findEntityByCsvFile(path)
      .ifPresent(e -> e.getKey().setCsvFilePath(newFilePath));
  }

  private Optional<Map.Entry<ColumnKey, String>> findEntityByCsvFile(final String path) {
    return lastKnownNames.entrySet().stream()
      .filter(e -> e.getKey().getCsvFilePath().equals(path))
      .findAny();
  }

  private static class ColumnKey {
    private String csvFilePath;
    private int columnIndex;

    private ColumnKey(final String path, final int index) {
      csvFilePath = path;
      columnIndex = index;
    }

    private String getCsvFilePath() {
      return csvFilePath;
    }

    private void setCsvFilePath(String csvFilePath) {
      this.csvFilePath = csvFilePath;
    }

    private int getColumnIndex() {
      return columnIndex;
    }

    private void setColumnIndex(int columnIndex) {
      this.columnIndex = columnIndex;
    }
  }

}









