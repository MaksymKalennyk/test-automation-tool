// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.PatternMatch;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.ui.ValidationInfo;

import javax.swing.*;
import java.lang.annotation.Annotation;
import java.util.Arrays;

public class ComboBoxValidationStrategy implements ValidationStrategy {

  private final Disposable disposable;

  public ComboBoxValidationStrategy(Disposable disposable) {
    this.disposable = disposable;
  }

  @Override
  public void addValidation(JComponent component, Annotation[] annotations) {
    ComboBox<String> comboBox = (ComboBox<String>)component;

    Arrays.stream(annotations)
      .filter(a -> a.annotationType().equals(PatternMatch.class))
      .findFirst()
      .ifPresent(a -> {
        PatternMatch pattern = ((PatternMatch)a);
        addValidation(component, pattern, comboBox);
      });
  }

  private void addValidation(JComponent component, PatternMatch pattern, ComboBox<String> comboBox) {
    new CustomComponentValidator(disposable)
      .withValidator(() -> validateComboBox(component, pattern, comboBox))
      .installOn(component)
      .revalidate();
  }

  private ValidationInfo validateComboBox(JComponent component, PatternMatch pattern, ComboBox<String> comboBox) {
    boolean isValid = FieldValidatorHolder.getAnnotationValidatorMap()
      .get(PatternMatch.class)
      .apply(pattern, comboBox.getSelectedItem().toString());
    if (!isValid) {
      return new ValidationInfo(pattern.errorMsg(), component);
    }
    return null;
  }
}
