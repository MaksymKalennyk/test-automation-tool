// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.parser;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.util.CsvUtils;
import com.intellij.openapi.vfs.VirtualFile;
import org.apache.log4j.Logger;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CsvFileWriter {

  private static final Logger log = Logger.getLogger(CsvFileWriter.class);

  public static void writeToCsv(List<List<CsvCell>> csvTable, VirtualFile file) {
    ApplicationManager.getApplication().runWriteAction(() -> {
      try {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(file.getOutputStream(null), StandardCharsets.UTF_8))) {
          if (csvTable.isEmpty()) {
            writer.write("");
            return;
          }
          int numberOfRows = csvTable.size();
          int numberOfColumns = csvTable.get(0).size();
          writeColumnsData(csvTable, numberOfColumns, writer);
          writer.newLine();
          writeRowsData(csvTable, numberOfRows, numberOfColumns, writer);
        }
      }
      catch (IOException e) {
        log.error("Can't write to file", e);
      }
    });
  }

  private static void writeColumnsData(List<List<CsvCell>> csvTable, int numberOfColumns, BufferedWriter writer) throws IOException {
    List<CsvCell> columnsRow = csvTable.get(0);
    for (int i = 0; i < numberOfColumns; i++) {
      String value = columnsRow.get(i).getValue();
      if (value != null) {
        writer.write(value);
      }
      if (i < numberOfColumns - 1) {
        writer.write(",");
      }
    }
  }

  private static void writeRowsData(List<List<CsvCell>> csvTable, int numberOfRows, int numberOfColumns, BufferedWriter writer)
    throws IOException {
    for (int i = 1; i < numberOfRows; i++) {
      for (int j = 0; j < numberOfColumns; j++) {
        String value = csvTable.get(i).get(j).getValue();
        if (value != null) {
          writer.write(CsvUtils.escapeCsvValue(value));
        }
        if (j < numberOfColumns - 1) {
          writer.write(",");
        }
      }
      writer.newLine();
    }
  }
}
