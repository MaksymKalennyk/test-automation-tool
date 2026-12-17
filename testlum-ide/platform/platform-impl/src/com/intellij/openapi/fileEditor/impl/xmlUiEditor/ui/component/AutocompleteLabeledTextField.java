// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.ui.popup.JBPopup;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.ui.JBColor;
import com.intellij.ui.awt.RelativePoint;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A custom text field component that provides auto-complete suggestions based on user input.
 * This field extends {@link LabeledTextField} and integrates with a {@link SuggestionProvider} to
 * dynamically display suggestions in a popup as the user types. It supports navigating through suggestions
 * using the keyboard and selecting suggestions by pressing Enter or clicking.
 */
public class AutocompleteLabeledTextField extends LabeledTextField {

  private JBPopup suggestionsPopup;
  private JList<SuggestionItem> suggestionList;
  private AtomicReference<Boolean> isSuggestionSelectionMade = new AtomicReference<>(false);
  private SuggestionProvider suggestionProvider;
  private final Map<AggregatedSuggestionProvider.Keys, Boolean> enabledSuggestions = new HashMap<>();

  /**
   * Constructs a new {@code AutocompleteLabeledTextField} with the specified label text and suggestion provider.
   * The suggestion provider is used to supply suggestions based on the project's current state.
   *
   * @param labelText          the label text to display for the text field
   * @param suggestionProvider the provider that supplies suggestions and handles file system subscriptions
   */
  public AutocompleteLabeledTextField(final String labelText, final SuggestionProvider suggestionProvider) {
    super(labelText);
    addSuggestionsListeners(suggestionProvider);
    this.suggestionProvider = suggestionProvider;
    replaceKeyListener();
    addFocusListener(new FocusAdapter() {
      @Override
      public void focusLost(FocusEvent e) {
        toddleSuggestionPopup(false);
      }
    });
  }

  private void addSuggestionsListeners(SuggestionProvider newSuggestionProvider) {
    AutocompleteLabeledTextField component = this;
    if(this.suggestionProvider != null){
      this.suggestionProvider.deregisterListeners(component);
    }
    newSuggestionProvider.addDocumentListener(component);
  }

  private void replaceKeyListener() {
    addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN) {
          e.consume();
        }
      }
    });
    addSuggestionsKeyListener();
  }

  private void addSuggestionsKeyListener() {
    AutocompleteLabeledTextField component = this;
    addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent e) {
        if (isSuggestionsPopupVisible()) {
          if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            int nextIndex = Math.min(suggestionList.getSelectedIndex() + 1, suggestionList.getModel().getSize() - 1);
            suggestionList.setSelectedIndex(nextIndex);
            suggestionList.ensureIndexIsVisible(nextIndex);
          } else if (e.getKeyCode() == KeyEvent.VK_UP) {
            int prevIndex = Math.max(suggestionList.getSelectedIndex() - 1, 0);
            suggestionList.setSelectedIndex(prevIndex);
            suggestionList.ensureIndexIsVisible(prevIndex);
          } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            String selectedValue = suggestionList.getSelectedValue().getSuggestion();
            if (selectedValue != null) {
              int startIndexForReplace = component.getSuggestionProvider().getInsertPosition(component, selectedValue);
              int endIndexForReplace = component.getSuggestionProvider().getEndPosition(component, selectedValue);
              processSuggestionSelection(component, startIndexForReplace, endIndexForReplace);
            }
            e.consume();
          } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            toddleSuggestionPopup(false);
          }
        }
      }
    });
  }

  /**
   * Renders the suggestions in a popup below the text field.
   * The suggestions are displayed in a scrollable list, allowing the user to navigate and select them.
   *
   * @param suggestionsList the list of filtered suggestions to display
   */
  public void showSuggestionsPopup(List<SuggestionItem> suggestionsList, SuggestionTriggerStrategy triggerStrategy) {
    suggestionList = new JBList<>(suggestionsList);
    suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    suggestionList.setSelectedIndex(0);
    AutocompleteLabeledTextField component = this;
    suggestionList.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        String selectedValue = suggestionList.getSelectedValue().getSuggestion();
        if (selectedValue != null) {
          int startIndexForReplace = triggerStrategy.calculateInsertIndex(component, selectedValue);
          int endIndexForReplace = triggerStrategy.calculateEndIndex(component, selectedValue);
          processSuggestionSelection(component, startIndexForReplace, endIndexForReplace);
        }
      }
    });
    addSuggestionListRenderer();
    JScrollPane scrollPane = new JBScrollPane(suggestionList);
    scrollPane.setPreferredSize(new Dimension(getWidth(), 100));

    showSuggestionPopup(scrollPane);
  }

  private void showSuggestionPopup(JScrollPane scrollPane) {
    if (suggestionsPopup != null && !suggestionsPopup.isDisposed()) {
      suggestionsPopup.cancel();
    }
    JBPopup newPopup = JBPopupFactory.getInstance()
      .createComponentPopupBuilder(scrollPane, null)
      .setRequestFocus(false)
      .setCancelOnClickOutside(true)
      .createPopup();
    this.suggestionsPopup = newPopup;
    SwingUtilities.invokeLater(() -> {
      if (isShowing() && !isSuggestionSelectionMade.get() && !newPopup.isDisposed() && !newPopup.isVisible()) {
        Point showPoint = new Point(0, this.getHeight());
        newPopup.show(new RelativePoint(this, showPoint));
      }
      resetSelection();
    });
  }

  private void processSuggestionSelection(AutocompleteLabeledTextField component, int startIndexForReplace, int endIndexForReplace) {
    String selectedValue = suggestionList.getSelectedValue().getSuggestion();
    if (selectedValue != null) {
      isSuggestionSelectionMade.set(true);
      String fullText = component.getText();
      String newInput = fullText.substring(0, startIndexForReplace) + selectedValue;
      newInput += fullText.substring(endIndexForReplace);
      component.setText(newInput);
      toddleSuggestionPopup(false);
    }
  }

  private void addSuggestionListRenderer() {
    suggestionList.setCellRenderer(new ListCellRenderer<>() {
      @Override
      public Component getListCellRendererComponent(JList<? extends SuggestionItem> list, SuggestionItem value, int index,
                                                    boolean isSelected, boolean cellHasFocus) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(true);
        JLabel mainLabel = new JLabel(value.getSuggestion());
        JLabel varLabel = new JLabel(value.getLabel());
        if (isSelected) {
          panel.setBackground(list.getSelectionBackground());
          mainLabel.setForeground(list.getSelectionForeground());
          varLabel.setForeground(list.getSelectionForeground());
        } else {
          panel.setBackground(list.getBackground());
          mainLabel.setForeground(list.getForeground());
          varLabel.setForeground(JBColor.GRAY);
        }
        mainLabel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        varLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        panel.add(mainLabel, BorderLayout.WEST);
        panel.add(varLabel, BorderLayout.EAST);
        return panel;
      }
    });
  }

  public void toddleSuggestionPopup(boolean open) {
    if (!open && suggestionsPopup != null && !suggestionsPopup.isDisposed()) {
      suggestionsPopup.cancel();
    }
  }

  public boolean isSuggestionsPopupVisible() {
    return suggestionsPopup != null && suggestionsPopup.isVisible();
  }

  public void resetSelection(){
    isSuggestionSelectionMade.set(false);
  }

  public SuggestionProvider getSuggestionProvider() {
    return suggestionProvider;
  }

  public void setSuggestionProvider(SuggestionProvider suggestionProvider) {
    AutocompleteLabeledTextField component = this;
    if(this.suggestionProvider != null){
      this.suggestionProvider.deregisterListeners(component);
    }
    addSuggestionsListeners(suggestionProvider);
    this.suggestionProvider = suggestionProvider;
  }

  public void enableSuggestionProvider(String providerKey, boolean enable){
    enabledSuggestions.put(SuggestionProviderHolder.getProviderKey(providerKey), enable);
  }

  public void enableSuggestionProvider(AggregatedSuggestionProvider.Keys providerKey, boolean enable){
    enabledSuggestions.put(providerKey, enable);
  }

  public Map<AggregatedSuggestionProvider.Keys, Boolean> getEnabledSuggestions() {
    return enabledSuggestions;
  }
}
