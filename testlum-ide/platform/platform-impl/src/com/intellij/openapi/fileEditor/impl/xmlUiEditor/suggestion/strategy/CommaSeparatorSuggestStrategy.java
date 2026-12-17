// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;

import javax.swing.event.DocumentEvent;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants.*;

public class CommaSeparatorSuggestStrategy implements SuggestionTriggerStrategy{
  @Override
  public void handleInsert(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider) {
    String textBeforeCaret = component.getText().substring(0, Math.min(component.getText().length(), component.getCaretPosition() + 1));
    if (textBeforeCaret.endsWith(COMMA_SYMBOL)){
      component.toddleSuggestionPopup(false);
      return;
    }
    provider.showSuggestions(false, component);
  }

  @Override
  public void handleRemove(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider) {
    provider.showSuggestions(false, component);
  }

  @Override
  public int calculateInsertIndex(AutocompleteLabeledTextField component, String suggestion) {
    String inputText = component.getText();
    String textBeforeCaret = inputText.substring(0, component.getCaretPosition());
    return textBeforeCaret.lastIndexOf(COMMA_SYMBOL) + 1;
  }

  @Override
  public int calculateEndIndex(AutocompleteLabeledTextField component, String suggestion) {
    String inputText = component.getText();
    int nextComma = inputText.indexOf(COMMA_SYMBOL, component.getCaretPosition());
    return nextComma == -1 ? inputText.length() : nextComma;
  }

  @Override
  public String extractInputToCompare(AutocompleteLabeledTextField component) {
    String inputText = component.getText();
    if (inputText.isEmpty()) {
      return "";
    }
    int endPos = Math.min(component.getCaretPosition() + 1, inputText.length());
    String textBeforeCaret = inputText.substring(0, endPos);
    int startInsertPosition = textBeforeCaret.lastIndexOf(COMMA_SYMBOL);
    if(startInsertPosition == -1){
      startInsertPosition = 0;
    } else {
      startInsertPosition++;
    }
    if (startInsertPosition > endPos) {
      return "";
    }
    return inputText.substring(startInsertPosition, endPos).trim();
  }
}
