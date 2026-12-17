// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.util;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.util.Disposer;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;

import static com.intellij.openapi.fileEditor.impl.shared.popups.info.InfoPopupUtil.CONFIG_FIELD_CHANGED_KEY;

public class ValidatorUtil {

  public static void resetInfoBorder(JTextComponent field) {
    field.setOpaque(false);
    Border border = UiUtil.createCompoundBorderForConfigField();
    field.setBorder(border);
    field.putClientProperty("Validator_OriginalBorder", border);
    field.putClientProperty(CONFIG_FIELD_CHANGED_KEY, null);
  }

  public static void revalidateComponent(JComponent component) {
    ComponentValidator.getInstance(component)
      .ifPresent(ComponentValidator::revalidate);
  }

  public static TextFieldValidator createTextFieldValidator() {
    Disposable disposable = Disposer.newDisposable();
    return new TextFieldValidator(disposable);
  }

}
