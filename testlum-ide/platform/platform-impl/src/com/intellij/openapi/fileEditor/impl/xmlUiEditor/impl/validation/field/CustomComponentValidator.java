// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.ui.ComponentValidator;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.event.*;

public class CustomComponentValidator extends ComponentValidator {

  public CustomComponentValidator(@NotNull Disposable parentDisposable) {
    super(parentDisposable);
  }

  @Override
  public ComponentValidator installOn(@NotNull JComponent component) {
    MouseListener mouseListener = new ValidationMouseListener();
    component.addMouseListener(mouseListener);
    return super.installOn(component);
  }

  private class ValidationMouseListener extends MouseAdapter {
    @Override
    public void mouseEntered(MouseEvent e) {
      showPopup();
    }

    @Override
    public void mouseExited(MouseEvent e) {
      hidePopup(false);
    }
  }
}
