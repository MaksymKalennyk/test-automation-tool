// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.entity;

import java.util.List;

public class CsvTable {

  private final List<List<CsvCell>> csvData;

  public CsvTable(List<List<CsvCell>> csvData) {
    this.csvData = csvData;
  }

  public void addColumn(CsvCell cell) {
    if (csvData.isEmpty()) return;
    csvData.get(0).add(cell);
  }

  public void addColumn(CsvCell cell, int index) {
    if (csvData.isEmpty() || index > csvData.get(0).size()) return;
    List<CsvCell> cells = csvData.get(index);
    cells.add(index, cell);
  }

  public void addRow(List<CsvCell> row) {
    csvData.add(row);
  }

  public List<List<CsvCell>> getCsvData() {
    return csvData;
  }

  public void removeRow(int row) {
    csvData.remove(row);
  }

}
