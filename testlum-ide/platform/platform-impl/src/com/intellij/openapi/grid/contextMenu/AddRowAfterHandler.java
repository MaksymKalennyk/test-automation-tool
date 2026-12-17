// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.generator.DataGenerator;
import com.intellij.openapi.grid.generator.FieldNames;
import com.intellij.openapi.grid.generator.GenerationType;
import com.intellij.openapi.grid.generator.GeneratorLocale;
import com.intellij.openapi.grid.generator.context.ContextMappingHolder;
import com.intellij.openapi.grid.generator.context.GenerationContext;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.grid.util.ActionDataUtil;
import com.intellij.openapi.grid.util.CsvMetadataUtil;
import com.intellij.openapi.grid.util.CustomJBTableUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.IntStream;

public class AddRowAfterHandler extends AbstractTableEventHandler {

  @Override
  protected void handle(CustomJBTable table, ActionEvent event, MenuDataHolder dataHolder) {
    HashMap<Integer, String> generatedRowsData = getGeneratedRowsData(table);
    int row = dataHolder.getRow();
    DefaultTableModel model = (DefaultTableModel)table.getModel();
    Object[] generatedData = new Object[model.getColumnCount()];
    IntStream.range(0, model.getColumnCount())
      .filter(i -> generatedRowsData.containsKey(i))
      .forEach(i -> generatedData[i] = generatedRowsData.get(i));
    model.insertRow(row + 1, generatedData);
    List<CsvCell> newRow = new ArrayList<>();
    IntStream.range(0, model.getColumnCount())
      .forEach(i -> newRow.add(new CsvCell(generatedRowsData.get(i))));
    table.getCsvTable().getCsvData().add(row + 2, newRow);
    SwingUtilities.invokeLater(() -> {
      table.revalidate();
      table.repaint();
    });
  }

  private HashMap<Integer, String> getGeneratedRowsData(CustomJBTable table) {
    HashMap<Integer, String> generatedRowsData = new HashMap<>();
    String filePathProperty = CustomJBTableUtils.getFilePathFromTable(table);
    if (filePathProperty != null) {
      List<ColumnGenerationType> generationTypes = CsvMetadataUtil.getMetadataWriter()
        .fetchTableColumnsGenerationTypeData(filePathProperty);
      for (ColumnGenerationType generationType : generationTypes) {
        generateDataForType(generationType, generatedRowsData);
      }
    }
    return generatedRowsData;
  }

  private static void generateDataForType(ColumnGenerationType generationType, HashMap<Integer, String> generatedRowsData) {
    String firstValue = generationType.firstBoundValue;
    String secondValue = generationType.secondBoundValue;
    GeneratorLocale locale = generationType.localeValue != null ?
                             GeneratorLocale.getEnumByUiLabel(generationType.localeValue) :
                             GeneratorLocale.US;
    String type = generationType.generationType;
    FieldNames fieldsDataAnno = ContextMappingHolder.getTypeData(GenerationType.getEnumByUiLabel(type));
    Class<? extends GenerationContext> contextClass = ContextMappingHolder.getContextType(fieldsDataAnno);
    if (contextClass != null) {
      GenerationContext context = ActionDataUtil.getGenerationContext(contextClass, 1, firstValue, secondValue);
      List<String> generatedValues = DataGenerator.generate(GenerationType.getEnumByUiLabel(type), context, locale);
      if (generatedValues.size() == 1) {
        generatedRowsData.put(generationType.columnIdx, generatedValues.get(0));
      }
    }
  }

  public record ColumnGenerationType(Integer columnIdx, String columnName, String generationType, String firstBoundValue, String secondBoundValue, String localeValue) {}
}
