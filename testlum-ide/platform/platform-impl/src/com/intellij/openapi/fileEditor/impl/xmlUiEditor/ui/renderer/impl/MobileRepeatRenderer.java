// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;

public class MobileRepeatRenderer extends RepeatRenderer {
  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get("mobilebrowserRepeat");
  }
}
