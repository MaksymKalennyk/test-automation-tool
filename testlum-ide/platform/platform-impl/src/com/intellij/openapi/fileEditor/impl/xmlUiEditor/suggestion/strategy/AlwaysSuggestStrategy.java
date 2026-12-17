// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;

import javax.swing.event.DocumentEvent;

public class AlwaysSuggestStrategy implements SuggestionTriggerStrategy {
  @Override
  public void handleInsert(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider) {
    provider.showSuggestions(false, component);
  }

  @Override
  public void handleRemove(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider) {
    provider.showSuggestions(false, component);
  }

  @Override
  public int calculateInsertIndex(AutocompleteLabeledTextField component, String suggestion) {
    return 0;
  }

  @Override
  public int calculateEndIndex(AutocompleteLabeledTextField component, String suggestion) {
    return component.getText().length();
  }

  @Override
  public String extractInputToCompare(AutocompleteLabeledTextField component) {
    return component.getText();
  }
}
