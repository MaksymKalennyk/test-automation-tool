// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

public class XmlParsingErrorPanel extends AbstractParsingErrorPanel {

  public XmlParsingErrorPanel(String errorMessage) {
    super(errorMessage);
  }

  @Override
  protected String getErrorTitle() {
    return "XML Parsing Error";
  }

}