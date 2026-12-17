// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.parser;

import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.util.text.Strings;

import java.util.ArrayList;
import java.util.List;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.CSV_DELIMITER;

public class CsvFileParser {

  private static final char QUOTE = '"';

  /**
   * Parses a single CSV line into a list of {@link CsvCell} objects.
   * <pre>
   * Input: {@code "test"}           → Output: {@code test}
   * Input: {@code "say ""hello"""}  → Output: {@code say "hello"}
   * Input: {@code "a, b, c"}        → Output: {@code a, b, c}
   * Input: {@code ""}               → Output: (empty string)
   * </pre>
   */
  public static List<CsvCell> parseLine(String line, int lineNumber, int numberOfColumns) throws IndexOutOfBoundsException {
    if (line == null || Strings.isEmpty(line)) {
      return new ArrayList<>();
    }
    List<CsvCell> csvRow = new ArrayList<>();
    StringBuilder wordBuilder = new StringBuilder();

    boolean inQuotes = false;
    int symbolIndex = 0;
    try {
      for (symbolIndex = 0; symbolIndex < line.length(); symbolIndex++) {
        char c = line.charAt(symbolIndex);
        if (c == QUOTE) {
          if (inQuotes) {
            if (symbolIndex + 1 < line.length() && line.charAt(symbolIndex + 1) == QUOTE) {
              wordBuilder.append(QUOTE); // "" becomes single "
              symbolIndex++; // Skip the next quote
            } else {
              inQuotes = false; // Closing quote - don't append
            }
          } else {
            inQuotes = true; // Opening quote - don't append
          }
        } else if (c == CSV_DELIMITER) {
          processComaDelimiter(inQuotes, wordBuilder, c, csvRow);
        } else {
          wordBuilder.append(c);
        }
      }
      addWordToRow(wordBuilder, csvRow);
      if (inQuotes) {
        throw new IndexOutOfBoundsException("Unclosed quote at the end of line.");
      }
      if (numberOfColumns != 0 && csvRow.size() != numberOfColumns) {
        throw new IndexOutOfBoundsException(String.format("Expected %d columns but found %d", numberOfColumns, csvRow.size()));
      }
    }
    catch (IndexOutOfBoundsException e) {
      throw new IndexOutOfBoundsException(String.format("CSV parsing failed at line %d, symbol number %d: %s",
                                                        lineNumber,
                                                        symbolIndex,
                                                        e.getMessage()));
    }
    return csvRow;
  }

  private static void processComaDelimiter(boolean inQuotes, StringBuilder wordBuilder, char c, List<CsvCell> csvRow) {
    if (inQuotes) {
      wordBuilder.append(c);
    } else {
      addWordToRow(wordBuilder, csvRow);
    }
  }

  private static void addWordToRow(StringBuilder wordBuilder, List<CsvCell> csvRow) {
    CsvCell csvCell = new CsvCell(wordBuilder.toString());
    csvRow.add(csvCell);
    wordBuilder.setLength(0);
  }
}
