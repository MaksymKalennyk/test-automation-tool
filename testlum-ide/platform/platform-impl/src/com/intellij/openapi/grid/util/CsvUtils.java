// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.util;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.entity.CsvTable;
import com.intellij.openapi.util.TextRange;
import com.intellij.util.ArrayUtil;

import java.util.List;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.*;

public class CsvUtils {

  private CsvUtils() {}

  public static String[][] getDataFromCsvTable(CsvTable csvTable) {
    if (isCsvTableEmpty(csvTable) || csvTable.getCsvData().size() <= 1) return new String[0][0];

    List<List<CsvCell>> csvDataTable = csvTable.getCsvData();
    int numberOfColumns = csvDataTable.get(0).size();
    int numberOfRows = csvDataTable.size();
    String[][] data = new String[numberOfRows - 1][numberOfColumns];

    for (int i = 1; i < numberOfRows; i++) {
      List<CsvCell> row = csvDataTable.get(i);
      for (int j = 0; j < numberOfColumns; j++) {
        String value = row.get(j).getValue();
        data[i - 1][j] = value;
      }
    }
    return data;
  }

  public static String[] getColumnsFromCsvTable(CsvTable csvTable) {
    if (isCsvTableEmpty(csvTable)) return ArrayUtil.EMPTY_STRING_ARRAY;

    List<List<CsvCell>> csvDataTable = csvTable.getCsvData();
    String[] columns = new String[csvDataTable.get(0).size()];
    for (int i = 0; i < csvDataTable.get(0).size(); i++) {
      columns[i] = csvDataTable.get(0).get(i).getValue();
    }
    return columns;
  }

  public static boolean isCsvTableEmpty(CsvTable csvTable) {
    return csvTable == null || csvTable.getCsvData().isEmpty();
  }

  public static String escapeCsvValue(String value) {
    if (value == null) return null;
    boolean hasToBeEscaped = false;
    for (char c : value.toCharArray()) {
      if ((c == CSV_DELIMITER || c == DOUBLE_QUOTE || c == NEW_LINE)) {
        hasToBeEscaped = true;
        break;
      }
    }
    if (!hasToBeEscaped) {
      return value;
    }
    StringBuilder sb = new StringBuilder();
    sb.append(DOUBLE_QUOTE);
    for (char c : value.toCharArray()) {
      if (c == DOUBLE_QUOTE) {
        sb.append(DOUBLE_QUOTE);
      }
      sb.append(c);
    }
    sb.append(DOUBLE_QUOTE);
    return sb.toString();
  }

  public static String getHeaderLine(final Document doc) {
    if (doc == null || doc.getLineCount() == 0) {
      return "";
    }
    int lineEndOffset = doc.getLineEndOffset(0);
    return doc.getText(new TextRange(0, lineEndOffset));
  }

  public static String[] parseLine(final String line) {
    if (line == null || line.trim().isEmpty()) {
      return new String[0];
    }
    return line.split(String.valueOf(CSV_DELIMITER));
  }
}
