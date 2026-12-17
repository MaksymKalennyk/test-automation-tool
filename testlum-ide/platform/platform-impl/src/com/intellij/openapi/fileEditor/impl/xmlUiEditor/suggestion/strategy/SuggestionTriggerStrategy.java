// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;

import javax.swing.event.DocumentEvent;

public interface SuggestionTriggerStrategy {
  void handleInsert(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider);
  void handleRemove(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider);
  int calculateInsertIndex(AutocompleteLabeledTextField component, String suggestion);
  int calculateEndIndex(AutocompleteLabeledTextField component, String suggestion);
  String extractInputToCompare(AutocompleteLabeledTextField component);
}
