// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;

import javax.swing.event.DocumentEvent;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants.*;

public class ConditionSuggestStrategy implements SuggestionTriggerStrategy{

  @Override
  public void handleInsert(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider) {
    String text = component.getText();
    int caretPos = component.getCaretPosition();
    if (text.isEmpty()) {
      return;
    }
    if(text.startsWith(LEFT_CURLY_BRACE)){
      component.resetSelection();
    }
    char lastChar = text.charAt(Math.max(0, caretPos - 1));
    if (Character.isLetterOrDigit(lastChar) || lastChar == ' ' ||
            (text.startsWith(LEFT_CURLY_BRACE) && !text.startsWith(DOUBLE_CURLY_BRACES_BEGINNING))) {
      provider.showSuggestions(false, component);
    }
  }

  @Override
  public void handleRemove(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider) {
    if (component.getText().isEmpty()) {
      component.toddleSuggestionPopup(false);
    } else {
      provider.showSuggestions(false, component);
    }
  }

  @Override
  public int calculateInsertIndex(AutocompleteLabeledTextField component, String suggestion) {
    String text = component.getText();
    if(text.isEmpty() || text.trim().equals(LEFT_CURLY_BRACE)){
      return -1;
    }
    int caretPos = component.getCaretPosition();
    int startOfWord = text.lastIndexOf(" ", Math.max(0, caretPos - 1)) + 1;
    if(text.startsWith(LEFT_CURLY_BRACE) &&
       !text.startsWith(DOUBLE_CURLY_BRACES_BEGINNING) && startOfWord == 0){
      startOfWord++;
    }
    return startOfWord;
  }

  @Override
  public int calculateEndIndex(AutocompleteLabeledTextField component, String suggestion) {
    String text = component.getText();
    int nextSpace = text.indexOf(" ", component.getCaretPosition());
    return nextSpace == -1 ? text.length() : nextSpace;
  }

  @Override
  public String extractInputToCompare(AutocompleteLabeledTextField component) {
    String text = component.getText();
    int caretPos = component.getCaretPosition();
    if (text.isEmpty() || text.trim().equals(LEFT_CURLY_BRACE)) {
      return "";
    }
    int endPos = Math.min(caretPos + 1, text.length());
    int startPos = text.lastIndexOf(" ", Math.max(0, caretPos)) + 1;
    String extractedInput = text.substring(startPos, endPos);
    return (extractedInput.startsWith(LEFT_CURLY_BRACE) && extractedInput.length() > 1) ?
                      extractedInput.substring(1) : extractedInput;
  }
}

