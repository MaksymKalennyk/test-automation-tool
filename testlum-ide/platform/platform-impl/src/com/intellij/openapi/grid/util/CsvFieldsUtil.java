// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.PanelListenersHolder;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.ui.DocumentAdapter;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.table.TableColumn;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.function.Consumer;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.BODY_ROW_MIN_WIDTH;
import static com.intellij.openapi.grid.constant.CsvTableUiConstant.BODY_ROW_WIDTH;

public class CsvFieldsUtil {

  private CsvFieldsUtil() {}

  public static void addChangeListener(JTextField textField, Consumer<String> consumer) {
    DocumentAdapter documentListener = new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        try {
          Document document = e.getDocument();
          consumer.accept(document.getText(0, document.getLength()));
        }
        catch (BadLocationException exception) {
          consumer.accept(textField.getText());
        }
      }
    };
    textField.getDocument().addDocumentListener(documentListener);
  }

  public static void addChangeListener(ComboBox<String> comboBox, Consumer<String> consumer) {
    ActionListener actionListener = e -> {
      Object selectedItem = comboBox.getSelectedItem();
      if (selectedItem instanceof String value) {
        consumer.accept(value);
      }
    };
    comboBox.addActionListener(actionListener);
  }

  public static void setColumnDefaultWidthOnAdd(int columnIdx,
                                           CustomJBTable table) {
    TableColumn newColumn = table.getColumnModel().getColumn(columnIdx);
    newColumn.setPreferredWidth(BODY_ROW_WIDTH);
    newColumn.setMinWidth(BODY_ROW_MIN_WIDTH);
  }

  public static void setColumnDefaultWidthFromResizeState(int columnIdx,
                                           CustomJBTable table,
                                           Map<String, Integer> savedPreferredColumnSized) {
    int columnSizeSaved;
    if (savedPreferredColumnSized.isEmpty()) {
      columnSizeSaved = BODY_ROW_WIDTH;
    } else {
      columnSizeSaved = savedPreferredColumnSized.getOrDefault(table.getColumnName(columnIdx), BODY_ROW_WIDTH);
    }
    TableColumn newColumn = table.getColumnModel().getColumn(columnIdx);
    newColumn.setPreferredWidth(columnSizeSaved);
    newColumn.setMinWidth(BODY_ROW_MIN_WIDTH);
  }
}
