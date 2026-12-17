// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.grid.contextMenu.MenuDataHolder;
import com.intellij.openapi.grid.editor.listener.VariationColumnNameTracker;
import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.generator.DataGenerator;
import com.intellij.openapi.grid.generator.FieldNames;
import com.intellij.openapi.grid.generator.GenerationType;
import com.intellij.openapi.grid.generator.GeneratorLocale;
import com.intellij.openapi.grid.generator.context.*;
import com.intellij.openapi.grid.ui.AddColumnDialog;
import com.intellij.openapi.grid.ui.ColumnContextData;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.util.text.Strings;
import com.intellij.util.containers.ContainerUtil;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.text.ParseException;
import java.util.Date;
import java.util.List;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.NEW_COLUMN_DEFAULT_NAME;
import static com.intellij.openapi.grid.generator.DataGenerator.DATE_FORMAT;

public class ActionDataUtil {


  private ActionDataUtil() {}

  public static @NotNull MenuDataHolder fetchMenuDataForColumnAdding(AddColumnDialog dialog, CustomJBTable uiTable, int column, int row) {
    ColumnContextData columnData = dialog.getColumnContextData();
    String name = Strings.isNotEmpty(columnData.getName()) ? columnData.getName() : "column";
    MenuDataHolder newColumnData = new MenuDataHolder(column, row, name);
    if (columnData.isGenerationEnabled() && !Strings.isEmptyOrSpaces(columnData.getType())) {
      String type = columnData.getType();
      int repeatNumber = uiTable.getRowCount();
      String locale = columnData.getLocale();
      FieldNames fieldsDataAnno = ContextMappingHolder.getTypeData(GenerationType.getEnumByUiLabel(type));
      Class<? extends GenerationContext> contextClass = ContextMappingHolder.getContextType(fieldsDataAnno);
      if  (contextClass != null) {
        GenerationContext context =
          getGenerationContext(contextClass, repeatNumber, columnData.getFirstValue(), columnData.getSecondValue());
        List<String> generatedValues = DataGenerator.generate(GenerationType.getEnumByUiLabel(type),
                                                              context, GeneratorLocale.getEnumByUiLabel(locale));
        newColumnData.setRepeatNumber(repeatNumber);
        newColumnData.setLocale(locale);
        newColumnData.setValues(generatedValues);
        CsvMetadataUtil.handleNewColumnAddingWithGeneration(newColumnData, GenerationType.getEnumByUiLabel(type), columnData, uiTable);
      }
    } else {
      CsvMetadataUtil.handleNewColumnAdding(uiTable, newColumnData);
    }
    VariationColumnNameTracker.getInstance(ActiveProjectHolder.getActiveProject())
      .onColumnInserted(uiTable.getCsvFileEditor().getFile(), newColumnData.getColumn());
    return newColumnData;
  }

  public static GenerationContext getGenerationContext(Class<? extends GenerationContext> contextClass, int repeatNumber,
                                                       String firstValue, String secondValue) {
    if (contextClass == SingleNumberContext.class && StringUtils.isNumeric(firstValue)) {
      return new SingleNumberContext(repeatNumber, Integer.parseInt(firstValue));
    } else if (contextClass == ValueContext.class) {
      return new ValueContext(repeatNumber, firstValue);
    } else if (contextClass == NumberBetweenContext.class && StringUtils.isNumeric(firstValue) && StringUtils.isNumeric(secondValue)) {
        return new NumberBetweenContext<>(repeatNumber, Integer.parseInt(firstValue), Integer.parseInt(secondValue));
    } else if (contextClass == NumberBetweenContext.class && isDateCorrectlyFormater(firstValue) && isDateCorrectlyFormater(secondValue)) {
        return new NumberBetweenContext<>(repeatNumber, formatDate(firstValue), formatDate(secondValue));
    } else if (contextClass == GenerationContext.class){
      return new GenerationContext(repeatNumber);
    }
    throw new IllegalArgumentException("Unknown generation context: " + contextClass);
  }

  public static boolean isDateCorrectlyFormater(String date) {
    try {
      DATE_FORMAT.parse(date);
      return true;
    } catch (ParseException e) {
      return false;
    }
  }

  public static Date formatDate(String date) {
    try {
      return DATE_FORMAT.parse(date);
    } catch (ParseException e) {
      throw new RuntimeException(e);
    }
  }

  public static boolean checkForColumnNameUnique(String columnName, CustomJBTable table) {
    if (table.getCsvTable() == null || table.getCsvTable().getCsvData() == null) {
      return false;
    }
    List<List<CsvCell>> cellList = table.getCsvTable().getCsvData();
    return cellList.isEmpty() || !ContainerUtil.exists(cellList.get(0), col -> columnName.equals(col.getValue()));
  }

  public static String generateUniqueDefaultColumnName(int activeColumnIndex) {
    return String.format("%s %d", NEW_COLUMN_DEFAULT_NAME, activeColumnIndex);
  }
}
