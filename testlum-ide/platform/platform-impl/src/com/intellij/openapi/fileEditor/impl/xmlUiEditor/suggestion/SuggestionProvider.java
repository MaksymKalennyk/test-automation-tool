// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * Interface for providing suggestions based on certain criteria for autocompleted inputs, such as file changes or project structure.
 * Implementations of this interface should provide suggestions dynamically and have the ability to
 * subscribe to file system changes to update suggestions accordingly.
 */
public abstract class SuggestionProvider {

  public interface Keys {
    String LOCATOR = "locator";
    String FROM_LOCATOR = "fromLocator";
    String TO_LOCATOR = "toLocator";
    String TAGS = "tags";
    String VARIATIONS = "variations";
    String FROM = "from";
    String HTTP = "http";
    String Alias = "alias";
    String API_ALIAS = "apiAlias";
    String HTTP_CONTENT_TYPE = "contentType";
    String CONDITION = "condition";
    String VARIABLE = "variable";
    String EXPECTED_FILES = "expectedFile";
    String PATH_QUERYABLE_FILES = "pathQueryableFile";
    String PATH_VAR = "pathVar";
    String DATASET = "dataset";
  }

  private DocumentListener documentListener;

  /**
   * Returns a list of suggestions based on the current state of the project.
   * Implementations should query the project state, such as file structure or contents,
   * to generate a list of relevant suggestions.
   *
   * @return a list of suggestions, typically based on the state of the project
   */
  public abstract List<SuggestionItem> getSuggestions();

  /**
   * Attaches a listener to suggestions change event. Since it's the only one
   * event that is a subject of interest for all components which use this
   * suggestion provider there is only one event type which is predefined.
   * Adding a {@code listener} to suggestions change allows to invoke a passed consumer
   * when list of {@code suggestions} is updated.
   * <p>
   * The main use-case for such listeners is adding a possibility to update
   * {@code suggestions} used in UI components without the necessity to redraw
   * (recreate) these components to reflect proper changes in suggestions' values.
   *
   * @param listener consumer for performing update of {@code suggestions} when they are updated
   */
  public abstract void addSuggestionsChangeListener(Consumer<List<String>> listener);

  /**
   * Displays the suggestions popup based on the current input in the text field.
   * Filters the list of suggestions provided by the {@link SuggestionProvider} and only shows
   * the relevant suggestions that match the current input.
   */
  public void showSuggestions(boolean isShownForcibly, AutocompleteLabeledTextField component) {
    String input = getInputToCompare(component).trim();
    if (input.isEmpty() && !isShownForcibly) {
      component.toddleSuggestionPopup(false);
      return;
    }
    List<SuggestionItem> filteredSuggestions = new ArrayList<>();
    List<SuggestionItem> suggestions = getSuggestions();
    suggestions.forEach(suggestion -> {
      if (matchesSuggestion(input, suggestion)) {
        filteredSuggestions.add(suggestion);
      }
    });
    if (filteredSuggestions.isEmpty()) {
      component.toddleSuggestionPopup(false);
      return;
    }
    component.showSuggestionsPopup(filteredSuggestions, getTriggerStrategy());
  }

  protected String getInputToCompare(AutocompleteLabeledTextField component) {
    return getTriggerStrategy().extractInputToCompare(component);
  }

  protected boolean matchesSuggestion(String input, SuggestionItem suggestion) {
    return suggestion.getSuggestion().toLowerCase(Locale.ROOT).contains(input.toLowerCase(Locale.ROOT));
  }

  public abstract SuggestionTriggerStrategy getTriggerStrategy();

  public abstract void setTriggerStrategy(SuggestionTriggerStrategy strategy);

  public void addDocumentListener(AutocompleteLabeledTextField component){
    DocumentListener documentListener = createDocumentListener(component);
    this.documentListener = documentListener;
    component.getDocument().addDocumentListener(documentListener);
    component.getEnabledSuggestions().put(getProviderKey(), true);

    component.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, InputEvent.CTRL_DOWN_MASK), "showSuggestions");
    component.getActionMap().put("showSuggestions", new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        showSuggestions(true, component);
      }
    });
  }

  private @NotNull DocumentListener createDocumentListener(AutocompleteLabeledTextField component) {
    SuggestionProvider provider = this;
    return new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) {
        if(!component.getEnabledSuggestions().get(getProviderKey())) return;
        getTriggerStrategy().handleInsert(e, component, provider);
      }

      @Override
      public void removeUpdate(DocumentEvent e) {
        if(!component.getEnabledSuggestions().get(getProviderKey())) return;
        getTriggerStrategy().handleRemove(e, component, provider);
      }

      @Override
      public void changedUpdate(DocumentEvent e) {
        // Not needed for plain text components
      }
    };
  }

  public void deregisterListeners(AutocompleteLabeledTextField component){
    if(component != null && documentListener != null) {
      component.getDocument().removeDocumentListener(documentListener);
    }
  }

  public int getInsertPosition(AutocompleteLabeledTextField component, String value){
    return getTriggerStrategy().calculateInsertIndex(component, value);
  }

  public int getEndPosition(AutocompleteLabeledTextField component, String value){
    return getTriggerStrategy().calculateEndIndex(component, value);
  }

  public static List<SuggestionItem> mapSuggestionsToItems(Map<String, List<String>> suggestions) {
    List<SuggestionItem> variables = new ArrayList<>();
    suggestions.forEach((key, value) -> {
      value.forEach(s -> {
        variables.add(new SuggestionItem(key, s));
      });
    });
    return variables;
  }

  public abstract AggregatedSuggestionProvider.Keys getProviderKey();

}
