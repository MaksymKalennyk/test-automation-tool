// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.function.Function;

public class VariableSuggestionTableCellEditor extends DefaultCellEditor {
  private final String label;
  private final XmlPreviewFileEditor fileEditor;
  private final Function<Integer, Node> rowToNodeMapper;
  private AutocompleteLabeledTextField currentField;
  private final AggregatedSuggestionProvider provider;


  public VariableSuggestionTableCellEditor(String label, XmlPreviewFileEditor fileEditor,
                                           Function<Integer, Node> rowToNodeMapper) {
    super(new JTextField());
    this.label = label;
    this.fileEditor = fileEditor;
    this.rowToNodeMapper = rowToNodeMapper;
    this.provider = AggregatedSuggestionProvider.createProvidersAggregation(
      fileEditor.getProject(), AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER
    );
  }

  @Override
  public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
    Node node = rowToNodeMapper.apply(row);
    if (node != null) {
      provider.initProviders(fileEditor);
    }
    currentField = createEditorField(value);
    return currentField;
  }


  @Override
  public Object getCellEditorValue() {
    return currentField != null ? currentField.getText() : "";
  }

  private AutocompleteLabeledTextField createEditorField(Object value) {
    AutocompleteLabeledTextField field = new AutocompleteLabeledTextField(label, provider);
    field.enableSuggestionProvider(SuggestionProvider.Keys.VARIABLE, true);
    UIFieldUtil.addInjectedValuesValidation(provider, field);

    if (value != null) {
      field.setText(value.toString());
    }
    setupLabelPlaceholderBehavior(field);
    return field;
  }


  private static void setupLabelPlaceholderBehavior(AutocompleteLabeledTextField field) {
    JLabel labelComponent = field.getLabelComponent();
    if (labelComponent == null) return;

    Runnable updateLabelVisibility = () ->
      labelComponent.setVisible(field.getText().isEmpty());

    updateLabelVisibility.run();

    field.getDocument().addDocumentListener(new DocumentListener() {
      public void insertUpdate(DocumentEvent e) { updateLabelVisibility.run(); }
      public void removeUpdate(DocumentEvent e) { updateLabelVisibility.run(); }
      public void changedUpdate(DocumentEvent e) { updateLabelVisibility.run(); }
    });
  }
}

