// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.validation;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.CustomComponentValidator;
import org.jetbrains.annotations.NotNull;

public class ConfigComponentValidator extends CustomComponentValidator {

  private int xOffset;
  private int yOffset = 11;

  public ConfigComponentValidator(@NotNull Disposable parentDisposable) {
    super(parentDisposable);
  }

  public ConfigComponentValidator(@NotNull Disposable parentDisposable, int xOffset, int yOffset) {
    super(parentDisposable);
    this.xOffset = xOffset;
    this.yOffset = yOffset;
  }

  @Override
  protected int customPopupTopOffset() {
    return yOffset;
  }

  @Override
  protected int customPopupXOffset() {
    return xOffset;
  }
}
