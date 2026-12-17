// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.ui;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigDialogUtil;
import com.intellij.openapi.fileEditor.impl.shared.ui.OpaqueDialogWrapper;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.grid.generator.FieldNames;
import com.intellij.openapi.grid.generator.GenerationType;
import com.intellij.openapi.grid.generator.GeneratorLocale;
import com.intellij.openapi.grid.generator.context.*;
import com.intellij.openapi.grid.util.ActionDataUtil;
import com.intellij.openapi.grid.util.CsvFieldsUtil;
import com.intellij.openapi.grid.util.CsvTableBundle;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.ui.ContextHelpLabel;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.EnumSet;

import static com.intellij.openapi.grid.constant.CsvTableUiConstant.COLUMN_NAME_TYPE_PROPERTY;
import static com.intellij.openapi.grid.constant.CsvTableUiConstant.FIELD_TYPE_PROPERTY_KEY;

public class AddColumnDialog extends OpaqueDialogWrapper {

  private JPanel panel;
  private JPanel randomDataPanel;
  private FieldNames fieldNames;
  private static final EnumSet<GenerationType> generationTypes = EnumSet.allOf(GenerationType.class);
  private static final EnumSet<GeneratorLocale> generationLocales = EnumSet.allOf(GeneratorLocale.class);
  private ColumnContextData columnContextData;
  private final CustomJBTable uiTable;
  private final int activeColumnIndex;
  private ComboBox<String> localeComboBox;

  public AddColumnDialog(CustomJBTable uiTable, int activeColumnIndex) {
    super(true);
    setTitle(CsvTableBundle.message("title.column.add"));
    init();
    this.uiTable = uiTable;
    this.activeColumnIndex = activeColumnIndex;
  }

  @Override
  protected @Nullable JComponent createCenterPanel() {
    columnContextData = new ColumnContextData();
    panel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.HORIZONTAL;
    addDialogTitle(gbc);
    gbc.gridwidth = 1;
    gbc.gridy = 1;
    gbc.insets = new Insets(5, 5, 5, 5);
    createColumnNameLabeledField(gbc);
    createRandomDataCheckBox(gbc);
    return panel;
  }

  private void addDialogTitle(final GridBagConstraints gbc) {
    JLabel title = GlobalConfigDialogUtil.styledLabel(
      TestlumConfigurationUiLabelsBundle.message("csv.dialog.add.column.title"), 20f, true);
    title.setHorizontalAlignment(SwingConstants.CENTER);
    gbc.insets = new Insets(5, 5, 15, 5);
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = GridBagConstraints.REMAINDER;
    gbc.anchor = GridBagConstraints.CENTER;
    panel.add(title, gbc);
  }

  private void createRandomDataCheckBox(GridBagConstraints gbc) {
    gbc.gridx = 0;
    gbc.gridy = 2;
    gbc.gridwidth = 2;

    int previousFill = gbc.fill;
    gbc.fill = GridBagConstraints.NONE;
    gbc.anchor = GridBagConstraints.WEST;
    JCheckBox enableGeneratorCheckBox = new JCheckBox(CsvTableBundle.message("label.generator.enable"));
    panel.add(enableGeneratorCheckBox, gbc);
    gbc.fill = previousFill;

    gbc.gridx = 0;
    gbc.gridy = 3;
    gbc.gridwidth = 2;
    randomDataPanel = createGeneratorPanel();
    randomDataPanel.setVisible(false);
    panel.add(randomDataPanel, gbc);

    enableGeneratorCheckBox.addItemListener(e -> {
      boolean isSelected = enableGeneratorCheckBox.isSelected();
      randomDataPanel.setVisible(isSelected);
      columnContextData.setGenerationEnabled(isSelected);
      panel.revalidate();
      panel.repaint();
      Window window = SwingUtilities.getWindowAncestor(panel);
      if (window != null) {
        window.setMinimumSize(null);
        window.pack();
      }
    });
  }

  private void createColumnNameLabeledField(GridBagConstraints gbc) {
    addLabel(panel, CsvTableBundle.message("label.column.name"), 0, 1, gbc, 1, true);
    JTextField columnNameField = new JTextField(20);
    columnNameField.putClientProperty(FIELD_TYPE_PROPERTY_KEY, COLUMN_NAME_TYPE_PROPERTY);
    CsvFieldsUtil.addChangeListener(columnNameField, columnContextData::setName);
    panel.add(columnNameField, gbc);
  }

  private JPanel createGeneratorPanel() {
    JPanel p = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(3, 3, 3, 3);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    createColumnTypeComboBox(p, gbc);
    return p;
  }

  private void createColumnTypeComboBox(JPanel p, GridBagConstraints gbc) {
    addLabel(p, CsvTableBundle.message("label.column.type"), 0, 0, gbc, 1, true);
    JComboBox<String> typeComboBox = new ComboBox<>(generationTypes.stream().map(GenerationType::getUiLabel).toArray(String[]::new));
    columnContextData.setType((String)typeComboBox.getSelectedItem());
    p.add(typeComboBox, gbc);
    
    gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
    JPanel dynamicPanel = new JPanel(new GridBagLayout());
    p.add(dynamicPanel, gbc);
    rebuildDynamicPanel(dynamicPanel, (String) typeComboBox.getSelectedItem());

    typeComboBox.addItemListener(getTypeComboBoxListener(p, dynamicPanel));
  }

  private ItemListener getTypeComboBoxListener(JPanel p, JPanel dynamicPanel) {
    return e -> {
      if (e.getStateChange() == ItemEvent.SELECTED) {
        String selected = (String)e.getItem();
        rebuildDynamicPanel(dynamicPanel, selected);
        columnContextData.setType(selected);
        Window window = SwingUtilities.getWindowAncestor(p);
        if (window != null) {
          window.setMinimumSize(null);
          window.pack();
        }
      }
    };
  }

  private void rebuildDynamicPanel(JPanel panel, String type) {
    Class<? extends GenerationContext> generationContext = getGenerationContextByType(type);
    resetPanelAndData(panel);
    String firstFieldName = fieldNames.firstField();
    String secondFieldName = fieldNames.secondField();
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(3, 3, 3, 3);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    createBoundFields(panel, generationContext, type, firstFieldName, gbc, secondFieldName);
    createLocaleComboBox(panel, gbc);
    panel.revalidate();
    panel.repaint();
  }

  private void resetPanelAndData(JPanel panel) {
    panel.removeAll();
    columnContextData.setFirstValue(null);
    columnContextData.setSecondValue(null);
    columnContextData.setLocale(null);
  }

  private Class<? extends GenerationContext> getGenerationContextByType(String type) {
    fieldNames = ContextMappingHolder.getTypeData(GenerationType.getEnumByUiLabel(type));
    return ContextMappingHolder.getContextType(fieldNames);
  }

  private void createBoundFields(JPanel panel,
                         Class<? extends GenerationContext> generationContext,
                         String generationType,
                         String firstFieldName,
                         GridBagConstraints gbc,
                         String secondFieldName) {
    JTextField firstValueField = new JTextField(15);
    JTextField secondValueField = new JTextField(15);
    gbc.insets = new Insets(2, 2, 2, 2);
    gbc.anchor = GridBagConstraints.LINE_START;
    String[] hintMessages = GenerationType.getEnumByUiLabel(generationType).getHints();
    if (generationContext == SingleNumberContext.class || generationContext == ValueContext.class) {
      addFieldWithLabel(panel, firstFieldName, gbc, 0, firstValueField, hintMessages[0]);
    } else if (generationContext == NumberBetweenContext.class) {
      addFieldWithLabel(panel, firstFieldName, gbc, 0, firstValueField, hintMessages[0]);
      addFieldWithLabel(panel, secondFieldName, gbc, 1,  secondValueField, hintMessages[1]);
    }
    CsvFieldsUtil.addChangeListener(firstValueField, columnContextData::setFirstValue);
    CsvFieldsUtil.addChangeListener(secondValueField,  columnContextData::setSecondValue);
  }

  private static void addFieldWithLabel(JPanel panel, String fieldName, GridBagConstraints gbc, int gridY, JTextField firstValueField, String hintMessage) {
    gbc.gridy = gridY;

    gbc.gridx = 0;
    gbc.weightx = 0.0;
    gbc.fill = GridBagConstraints.NONE;
    gbc.anchor = GridBagConstraints.LINE_START;
    gbc.insets = new Insets(0, 0, 0, 5);
    panel.add(new JLabel(fieldName), gbc);

    gbc.gridx = 1;
    gbc.weightx = 1.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(0, 0, 0, 5);
    panel.add(firstValueField, gbc);

    JComponent helpIcon = ContextHelpLabel.create(hintMessage);

    gbc.gridx = 2;
    gbc.weightx = 0.0;
    gbc.fill = GridBagConstraints.NONE;
    gbc.insets = new Insets(0, 0, 0, 0);
    panel.add(helpIcon, gbc);
  }

  private void createLocaleComboBox(JPanel panel, GridBagConstraints gbc) {
    addLabel(panel, CsvTableBundle.message("label.generator.locale"), 0, 2, gbc, 1, true);
    if (localeComboBox == null) {
      localeComboBox = new ComboBox<>(generationLocales.stream().map(GeneratorLocale::getUiLabel).toArray(String[]::new));
    }
    columnContextData.setLocale((String)localeComboBox.getSelectedItem());
    panel.add(localeComboBox, gbc);
    CsvFieldsUtil.addChangeListener(localeComboBox, columnContextData::setLocale);
  }

  private static void addLabel(JPanel panel, String fieldName, int gridX, int gridY, GridBagConstraints gbc, int position, boolean horizontal) {
    gbc.gridx = gridX;
    gbc.gridy = gridY;
    panel.add(new JLabel(fieldName + ": "), gbc);
    if (horizontal) {
      gbc.gridx = position;
    } else {
      gbc.gridy = position;
    }
  }

  @Override
  protected @Nullable ValidationInfo doValidate() {
    String columnName = columnContextData.getName();
    if (StringUtil.isEmptyOrSpaces(columnName)) {
      columnName = ActionDataUtil.generateUniqueDefaultColumnName(activeColumnIndex);
      columnContextData.setName(columnName);
    }
    if (!ActionDataUtil.checkForColumnNameUnique(columnName, uiTable)) {
      JComponent nameComponent = UIUtils
        .findComponentWithClientProperty(panel, FIELD_TYPE_PROPERTY_KEY, COLUMN_NAME_TYPE_PROPERTY);
      if (nameComponent instanceof JTextField) {
        return new ValidationInfo(CsvTableBundle.message("label.generator.unique.error"), nameComponent);
      }
    }
    return null;
  }

  public FieldNames getFieldNames() {
    return fieldNames;
  }

  public ColumnContextData getColumnContextData() {
    return columnContextData;
  }

}
