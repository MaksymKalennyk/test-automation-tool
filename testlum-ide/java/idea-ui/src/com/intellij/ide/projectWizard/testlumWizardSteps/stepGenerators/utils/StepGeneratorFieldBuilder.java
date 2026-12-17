// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils;

import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.WizardTextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils.wrapComponentWithFixedHeight;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.WIZARD_FIELD_HEIGHT;

public class StepGeneratorFieldBuilder {

  private LabeledTextField field;
  private GridBagConstraints gbc;
  private JPanel panel;
  private List<ValidationRule> validationRules;
  private WizardTextFieldValidator validator;

  public StepGeneratorFieldBuilder(GridBagConstraints gbc, JPanel panel) {
    this.gbc = gbc;
    this.panel = panel;
    this.field = null;
  }

  public StepGeneratorFieldBuilder create(String label, String text) {
    this.field = new LabeledTextField(label);
    field.setText(text != null ? text : "");
    return this;
  }

  public StepGeneratorFieldBuilder nextRow() {
    gbc.gridy++;
    return this;
  }

  public StepGeneratorFieldBuilder withAction(Consumer<String> setDataAction, List<Runnable> runnables) {
    runnables.add(() -> setDataAction.accept(field.getText()));
    return this;
  }

  public StepGeneratorFieldBuilder withValidation(WizardTextFieldValidator validator, ValidationRule... rules) {
    checkForFieldCreation();
    validationRules = List.of(rules);
    this.validator = validator;
    if (ContainerUtil.exists(rules, rule -> rule == ValidationRule.NOT_EMPTY)) {
      field.markLabelAsRequired();
    }
    return this;
  }

  public StepGeneratorFieldBuilder withClientProperty(Object key, Object value) {
    checkForFieldCreation();
    field.putClientProperty(key, value);
    field.putClientProperty(String.valueOf(key).concat(field.getLabelText()), value);
    return this;
  }

  public LabeledTextField build() {
    checkForFieldCreation();
    panel.add(wrapComponentWithFixedHeight(field, WIZARD_FIELD_HEIGHT), gbc);
    if (validator != null && validationRules != null && !validationRules.isEmpty()) {
      field.putClientProperty("validationRules", validationRules);
      validator.addValidation(field);
    }
    return field;
  }

  private void checkForFieldCreation() {
    if (field == null) {
      throw new IllegalStateException("Field hasn't been created");
    }
  }
}
