// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.AbstractTagRenderer;

public class DefaultTagRenderer extends AbstractTagRenderer {
  private Tag<?> tag;

  @Override
  public Tag<?> getTag() {
    return tag;
  }

  public void setTag(Tag<?> tag) {
    this.tag = tag;
  }
}
