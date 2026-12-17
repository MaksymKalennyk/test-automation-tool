// Copyright 2000-2025 JetBrains s.r.o. and contributors.
// Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Decimal;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Number;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledSpinner;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.util.ReflectionUtil;

import javax.swing.*;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Arrays;

public class SpinnerValidationStrategy implements ValidationStrategy {

  private static final int HIDE_DELAY_MS = 80;

  private final Disposable disposable;

  public SpinnerValidationStrategy(Disposable disposable) {
    this.disposable = disposable;
  }

  @Override
  public void addValidation(JComponent component, Annotation[] annotations) {
    JSpinner spinner = (JSpinner)component;

    Arrays.stream(annotations)
      .filter(a -> a.annotationType().equals(Number.class) || a.annotationType().equals(Decimal.class))
      .findFirst()
      .ifPresent(a -> addValidation(a, spinner));
  }

  private void addValidation(Annotation numberRestriction, JSpinner spinner) {
    createSpinnerValidator(spinner)
      .withValidator(() -> validateSpinner(numberRestriction, spinner))
      .installOn(spinner)
      .revalidate();
  }

  private ComponentValidator createSpinnerValidator(JSpinner spinner) {
    if (!(spinner instanceof LabeledSpinner labeledSpinner)) {
      return new CustomComponentValidator(disposable);
    }

    return new CustomComponentValidator(disposable) {
      @Override
      protected void hidePopup(boolean now) {
        if (now) {
          super.hidePopup(true);
          return;
        }

        Timer timer = new Timer(HIDE_DELAY_MS, event -> {
          if (!labeledSpinner.isMouseInsideSpinner()) {
            super.hidePopup(false);
          }
        });

        timer.setRepeats(false);
        timer.start();
      }
    };
  }

  private ValidationInfo validateSpinner(Annotation numberRestriction, JSpinner spinner) {
    boolean isValid = FieldValidatorHolder.getAnnotationValidatorMap()
      .get(numberRestriction.annotationType())
      .apply(numberRestriction, spinner.getValue().toString());

    if (!isValid) {
      try {
        Method errorMsg = ReflectionUtil.getMethod(numberRestriction.annotationType(), "errorMsg");
        return new ValidationInfo((String)errorMsg.invoke(numberRestriction), spinner);
      }
      catch (Exception e) {
        return new ValidationInfo(e.getMessage(), spinner);
      }
    }

    return null;
  }
}