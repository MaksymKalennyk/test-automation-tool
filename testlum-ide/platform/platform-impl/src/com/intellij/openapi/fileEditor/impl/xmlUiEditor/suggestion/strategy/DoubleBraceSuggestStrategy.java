// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;

import javax.swing.event.DocumentEvent;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants.*;

public class DoubleBraceSuggestStrategy implements SuggestionTriggerStrategy{

  @Override
  public void handleInsert(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider) {
    String textBeforeCaret = component.getText().substring(0, Math.min(component.getText().length(), component.getCaretPosition() + 1));
    int index = textBeforeCaret.lastIndexOf(DOUBLE_CURLY_BRACES_BEGINNING);
    if(index != -1){
      provider.showSuggestions(false, component);
    }
  }

  @Override
  public void handleRemove(DocumentEvent e, AutocompleteLabeledTextField component, SuggestionProvider provider) {
    String text = component.getText();
    int caretPosition = component.getCaretPosition();
    if (text.isEmpty() || caretPosition == 0) {
      component.toddleSuggestionPopup(false);
      return;
    }
    int safeCaretPosition = Math.min(caretPosition, text.length());
    int endIndex = Math.max(0, safeCaretPosition - 1);
    String textBeforeCaret = text.substring(0, endIndex);
    int index = textBeforeCaret.indexOf(DOUBLE_CURLY_BRACES_BEGINNING);
    if (index != -1) {
      provider.showSuggestions(false, component);
    } else {
      component.toddleSuggestionPopup(false);
    }
  }

  @Override
  public int calculateInsertIndex(AutocompleteLabeledTextField component, String suggestion) {
    String inputText = component.getText();
    String textBeforeCaret = inputText.substring(0, component.getCaretPosition());
    if(textBeforeCaret.lastIndexOf(DOUBLE_CURLY_BRACES_BEGINNING) <
                    textBeforeCaret.lastIndexOf(DOUBLE_CURLY_BRACES_ENDING)){
      return -1;
    }
    return textBeforeCaret.lastIndexOf(DOUBLE_CURLY_BRACES_BEGINNING);
  }

  @Override
  public int calculateEndIndex(AutocompleteLabeledTextField component, String suggestion) {
    String text = component.getText();
    int caretPos = component.getCaretPosition();
    int nextSpace = text.indexOf(" ", caretPos);
    int nextBrace = text.indexOf(DOUBLE_CURLY_BRACES_ENDING, caretPos);
    if (nextSpace == -1 && nextBrace == -1) {
      return text.length();
    }
    
    if (nextSpace != -1 && (nextBrace == -1 || nextSpace < nextBrace)) {
      return nextSpace;
    } else {
      return nextBrace + DOUBLE_CURLY_BRACES_ENDING.length();
    }
  }

  @Override
  public String extractInputToCompare(AutocompleteLabeledTextField component) {
    String inputText = component.getText();
    int caretPosition = component.getCaretPosition();
    if (caretPosition <= 0 || inputText.isEmpty()) {
      return "";
    }
    String textBeforeCaret = inputText.substring(0, Math.min(component.getCaretPosition() + 1, inputText.length()));
    int startInsertPosition = textBeforeCaret.lastIndexOf(DOUBLE_CURLY_BRACES_BEGINNING);
    if(startInsertPosition == -1){
      startInsertPosition = inputText.substring(0, Math.min(component.getCaretPosition(), inputText.length()) - 1).length();
    }
    return inputText.substring(startInsertPosition, Math.min(component.getCaretPosition(), inputText.length() - 1) + 1);
  }
}
