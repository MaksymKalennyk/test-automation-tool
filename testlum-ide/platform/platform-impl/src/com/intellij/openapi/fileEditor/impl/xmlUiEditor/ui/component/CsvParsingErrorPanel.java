// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

public class CsvParsingErrorPanel extends AbstractParsingErrorPanel {

  public CsvParsingErrorPanel(String errorMessage) {
    super(errorMessage);
  }

  @Override
  protected String getErrorTitle() {
    return "CSV Parsing Error";
  }

}