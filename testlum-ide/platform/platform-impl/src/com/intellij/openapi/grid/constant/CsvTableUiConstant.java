// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.constant;

import java.awt.*;

public class CsvTableUiConstant {

  public static final Color EVEN_ROW = new Color(45, 45, 45);
  public static final Color ODD_ROW = new Color(50, 50, 50);
  public static final Color HOVER_COLOR = new Color(70, 75, 85);
  public static final Color SELECTION_COLOR = new Color(67, 67, 85);
  public static final Color CELL_BORDER = new Color(70, 70, 70);

  public static final int HEADER_HEIGHT = 30;
  public static final int BODY_ROW_HEIGHT = 28;
  public static final int BODY_ROW_WIDTH = 100;
  public static final int BODY_ROW_MIN_WIDTH = 25;

  public static final char CSV_DELIMITER = ',';
  public static final char DOUBLE_QUOTE = '"';
  public static final char NEW_LINE = '\n';
  public static final String NEW_COLUMN_DEFAULT_NAME = "column";
  public static final String FILE_PATH_PROPERTY_KEY = "tableFilePath";
  public static final String FIELD_TYPE_PROPERTY_KEY = "fieldType";
  public static final String COLUMN_NAME_TYPE_PROPERTY = "columnName";

  public static final String GENERATION_ERROR_TITLE = "Format Error";
  public static final String GENERATION_ERROR_MESSAGE = "Generation error, please see correct format";

}
