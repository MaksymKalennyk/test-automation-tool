// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl;


import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.PaletteTab;

public class DatabasesCatalogueGroupItem extends AbstractAnnotatedCatalogueGroupItem {

  @Override
  protected PaletteTab tab() {
    return PaletteTab.DATABASES;
  }
}
