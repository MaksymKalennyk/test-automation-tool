// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.ui.DocumentAdapter;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import java.awt.*;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils.wrapComponentWithFixedHeight;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.WIZARD_FIELD_HEIGHT;

public class StepGeneratorFieldUtil {

  public static LabeledTextField createFieldWithRunnableAction(String label, String text, Consumer<String> setDataAction, java.util.List<Runnable> runnables, GridBagConstraints gbc, JPanel panel) {
    gbc.gridy++;
    LabeledTextField field = new LabeledTextField(label);
    field.setText(text != null ? text : "");
    panel.add(wrapComponentWithFixedHeight(field, WIZARD_FIELD_HEIGHT), gbc);
    runnables.add(() -> setDataAction.accept(field.getText()));

    return field;
  }

  public static void addCheckBoxWithAlignment(JCheckBox checkBox, JPanel checkBoxesPanel, GridBagConstraints gbc) {
    JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    wrapper.add(checkBox);
    checkBoxesPanel.add(wrapper, gbc);
  }

  public static JCheckBox createCheckboxWithRunnableAction(String label, GridBagConstraints gbc, JPanel panel,
                                                  java.util.List<Runnable> runnables, BooleanSupplier supplier, Consumer<Boolean> consumer){
    gbc.gridy++;
    JCheckBox checkBox = new JCheckBox(label);
    checkBox.setSelected(supplier.getAsBoolean());
    runnables.add(() -> consumer.accept(checkBox.isSelected()));
    addCheckBoxWithAlignment(checkBox, panel, gbc);
    return checkBox;
  }

  public static void createCheckboxWithRunnableAction(String label, GridBagConstraints gbc, JPanel panel,
                                                      java.util.List<Runnable> runnables, BooleanSupplier supplier, Consumer<Boolean> consumer,
                                                      boolean horizontalAlignment){
    if (horizontalAlignment) gbc.gridx++;
    JCheckBox checkBox = new JCheckBox(label);
    checkBox.setSelected(supplier.getAsBoolean());
    runnables.add(() -> consumer.accept(checkBox.isSelected()));
    addCheckBoxWithAlignment(checkBox, panel, gbc);
  }

  public static LabeledComboBox createComboBoxWithRunnableAction(String label, GridBagConstraints gbc, JPanel panel, String[] values,
                                                      java.util.List<Runnable> runnables, String text, Consumer<String> consumer){
    gbc.gridy++;
    LabeledComboBox comboBox = new LabeledComboBox(label);
    comboBox.setModel(new DefaultComboBoxModel<>(values));
    if (text != null) {
      comboBox.setSelectedItem(text);
    }
    panel.add(wrapComponentWithFixedHeight(comboBox, WIZARD_FIELD_HEIGHT), gbc);
    runnables.add(() -> consumer.accept((String)comboBox.getSelectedItem()));
    return comboBox;
  }

  public static void addFieldChangeListener(Consumer<String> action, LabeledTextField field) {
    field.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        action.accept(field.getText());
      }
    });
  }

}
