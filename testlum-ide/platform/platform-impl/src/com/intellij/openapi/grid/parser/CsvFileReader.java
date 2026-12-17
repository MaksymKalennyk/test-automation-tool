// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.parser;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.vfs.VirtualFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvFileReader {

  public static List<List<CsvCell>> readCsvFromVirtualFile(VirtualFile file) throws IndexOutOfBoundsException, IOException {
    return ReadAction.compute(() -> {
      List<List<CsvCell>> csvTable = new ArrayList<>();
      try (InputStream inputStream = file.getInputStream();
           InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
           BufferedReader bufferedReader = new BufferedReader(reader)) {
        String row;
        int numberOfLines = 0;
        int numberOfColumns = 0;
        while ((row = bufferedReader.readLine()) != null) {
          numberOfLines++;
          List<CsvCell> cellRow = CsvFileParser.parseLine(row, numberOfLines, numberOfColumns);
          if (!cellRow.isEmpty()) {
            numberOfColumns = numberOfColumns == 0 ? cellRow.size() : numberOfColumns;
            csvTable.add(cellRow);
          }
        }
      }
      return csvTable;
    });
  }

}
